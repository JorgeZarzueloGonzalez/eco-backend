package es.jorgezarzuelo.eco_backend.importer;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.album.AlbumRepository;
import es.jorgezarzuelo.eco_backend.artist.Artist;
import es.jorgezarzuelo.eco_backend.artist.ArtistRepository;
import es.jorgezarzuelo.eco_backend.common.EcoProperties;
import es.jorgezarzuelo.eco_backend.track.ArtistRole;
import es.jorgezarzuelo.eco_backend.track.Track;
import es.jorgezarzuelo.eco_backend.track.TrackRepository;

@Service
public class MusicProcessorService {

    private final TrackRepository trackRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private static final Logger log = LoggerFactory.getLogger(MusicProcessorService.class);
    private final EcoProperties ecoProperties;

    public MusicProcessorService(TrackRepository trackRepository, ArtistRepository artistRepository,
            AlbumRepository albumRepository, EcoProperties ecoProperties) {
        this.trackRepository = trackRepository;
        this.artistRepository = artistRepository;
        this.albumRepository = albumRepository;
        this.ecoProperties = ecoProperties;
    }

    @Transactional
    public void processFolder() throws Exception {

        File folder = ecoProperties.storage().raw().toFile();
        File[] files = folder.listFiles((dir, name) -> name.toLowerCase().endsWith(".mp3"));

        if (files == null)
            return;

        for (File file : files) {

            Mp3File mp3 = new Mp3File(file);

            if (!mp3.hasId3v2Tag())
                continue;

            ID3v2 tag = mp3.getId3v2Tag();

            String title = safe(tag.getTitle());
            String artistRaw = safe(tag.getArtist());
            String albumRaw = safe(tag.getAlbum());
            Integer releaseYear = safe(tag.getYear()).matches("\\d{4}") ? Integer.parseInt(tag.getYear()) : null;
            int duration = (int) mp3.getLengthInSeconds();
            // Extraer artistas (antes de "feat.", "&", ",", etc.)
            List<String> artistParts = parseArtistNames(artistRaw);

            // Comprobar si ya existen los artistas y obtener sus entidades
            List<Artist> artists = new ArrayList<>();
            for (String artist : artistParts) {
                Artist artistEntity = artistRepository.findByNameIgnoreCase(artist)
                        .orElseGet(() -> {
                            Artist newArtist = new Artist();
                            newArtist.setName(artist);
                            return artistRepository.save(newArtist);
                        });
                artists.add(artistEntity);
            }

            Artist mainArtist = artists.get(0); // Asumimos que el primer artista es el principal

            // Comprobar si el álbum ya existe, si no crearlo y crear el archivo de portada
            Optional<Album> existingAlbum = albumRepository.findByTitleIgnoreCaseAndArtist(albumRaw, mainArtist);
            Album album = existingAlbum.isPresent() ? existingAlbum.get()
                    : createAlbum(tag, albumRaw, releaseYear, mainArtist);

            if (trackRepository.existsByTitleAndMainArtistId(title, mainArtist.getId())) {
                log.warn("Duplicate detected: {} - {}", title, mainArtist.getName());
                file.delete();
                continue;
            }

            // 1️ Guardar en base de datos
            Track track = new Track();
            track.setTitle(title);
            for (int i = 0; i < artists.size(); i++) {
                if (i == 0) {
                    track.addArtist(artists.get(i), ArtistRole.MAIN);
                } else {
                    track.addArtist(artists.get(i), ArtistRole.FEATURED);
                }
            }
            track.setArtistCreditRaw(artistRaw);
            track.setAlbum(album);
            track.setDurationSeconds(duration);
            track.setTrackNumber(parsePositiveNumber(tag.getTrack()));
            track.setDiscNumber(parsePositiveNumber(tag.getPartOfSet()));

            // 2️ Guardar primero para obtener ID
            track = trackRepository.save(track);

            // Ahora YA tenemos ID
            Long id = track.getId();

            // 3️ Crear nombre con ID
            String newFileName = String.format("%s-%s(%d).mp3", mainArtist.getName(), title, id);
            newFileName = sanitizeFileName(newFileName);

            Path newPath = ecoProperties.storage().library().resolve(newFileName);

            // 4️ Mover archivo
            Files.move(file.toPath(), newPath, StandardCopyOption.REPLACE_EXISTING);

            // 5️ Actualizar filePath
            track.setFilePath(newFileName);

            log.info("Processed: {}", newFileName);
        }
    }

    private Album createAlbum(ID3v2 tag, String albumRaw, Integer releaseYear, Artist mainArtist) throws IOException {
        Album album = new Album();
        album.setTitle(albumRaw);
        album.setArtist(mainArtist);
        album.setReleaseYear(releaseYear);
        byte[] coverData = tag.getAlbumImage();
        String mime = tag.getAlbumImageMimeType();
        String coverFileName = String.format("%s-%s.%s", mainArtist.getName(), albumRaw, mime.split("/")[1]);
        coverFileName = sanitizeFileName(coverFileName);
        Path coverPath = ecoProperties.storage().covers().resolve(coverFileName);
        Files.write(coverPath, coverData);
        album.setCoverFilePath(coverFileName);
        return albumRepository.save(album);
    }

    private Integer parsePositiveNumber(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String number = raw.split("/")[0].strip();
        if (!number.matches("\\d+")) {
            return null;
        }
        return Integer.parseInt(number) == 0 ? null : Integer.parseInt(number);
    }

    private String safe(String value) {
        return value == null ? "Unknown" : value;
    }

    private String sanitizeFileName(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private List<String> parseArtistNames(String artistRaw) {
        return Arrays.stream(artistRaw
                .split("(?i),|feat\\.|ft\\.|featuring"))
                .map(s -> s.trim())
                .filter(s -> !s.isEmpty())
                .distinct()
                .toList();
    }
}