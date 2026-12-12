package es.jorgezarzuelo.eco_backend.service;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.mpatric.mp3agic.ID3v2;
import com.mpatric.mp3agic.Mp3File;

import es.jorgezarzuelo.eco_backend.config.EcoProperties;
import es.jorgezarzuelo.eco_backend.model.Album;
import es.jorgezarzuelo.eco_backend.model.Artist;
import es.jorgezarzuelo.eco_backend.model.Song;
import es.jorgezarzuelo.eco_backend.repository.AlbumRepository;
import es.jorgezarzuelo.eco_backend.repository.ArtistRepository;
import es.jorgezarzuelo.eco_backend.repository.SongRepository;

@Service
public class MusicProcessorService {

    private final SongRepository songRepository;
    private final ArtistRepository artistRepository;
    private final AlbumRepository albumRepository;
    private static final Logger log = LoggerFactory.getLogger(MusicProcessorService.class);
    private final EcoProperties ecoProperties;

    public MusicProcessorService(SongRepository songRepository, ArtistRepository artistRepository,
            AlbumRepository albumRepository, EcoProperties ecoProperties) {
        this.songRepository = songRepository;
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
            int releaseYear = safe(tag.getYear()).matches("\\d{4}") ? Integer.parseInt(tag.getYear()) : 0;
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
            Album album;
            if (albumRepository.existsByTitleIgnoreCaseAndArtist(albumRaw, mainArtist)) {
                album = albumRepository.findByTitleIgnoreCaseAndArtist(albumRaw, mainArtist).orElse(null);
            } else {
                album = new Album();
                album.setTitle(albumRaw);
                album.setArtist(mainArtist);
                album.setReleaseYear(releaseYear);
                byte[] coverData = tag.getAlbumImage();
                String mine = tag.getAlbumImageMimeType();
                String coverFileName = String.format("%s-%s.%s", mainArtist.getName(), albumRaw, mine.split("/")[1]);
                Path coverPath = ecoProperties.storage().covers().resolve(sanitizeFileName(coverFileName));
                Files.write(coverPath, coverData);
                coverFileName = sanitizeFileName(coverFileName);
                album.setCoverFilePath(coverFileName);
                album = albumRepository.save(album);
            }

            if (songRepository.existsByTitleIgnoreCaseAndMainArtist(title, mainArtist)) {
                log.warn("Duplicate detected: {} - {}", title, mainArtist.getName());
                file.delete();
                continue;
            }

            // 1️ Guardar en base de datos
            Song song = new Song();
            song.setTitle(title);
            song.setArtists(artists);
            song.setMainArtist(mainArtist); // Asumimos que el primer artista es el principal para búsquedas rápidas
            song.setArtistCreditRaw(artistRaw);
            song.setAlbum(album);
            song.setDuration(duration);

            // 2️ Guardar primero para obtener ID
            song = songRepository.save(song);

            // Ahora YA tenemos ID
            Long id = song.getId();

            // 3️ Crear nombre con ID
            String newFileName = String.format("%s-%s(%d).mp3", song.getMainArtist().getName(), title, id);
            newFileName = sanitizeFileName(newFileName);

            Path newPath = ecoProperties.storage().library().resolve(newFileName);

            // 4️ Mover archivo
            Files.move(file.toPath(), newPath, StandardCopyOption.REPLACE_EXISTING);

            // 5️ Actualizar filePath
            song.setFilePath(newFileName);

            log.info("Processed: {}", newFileName);
        }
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