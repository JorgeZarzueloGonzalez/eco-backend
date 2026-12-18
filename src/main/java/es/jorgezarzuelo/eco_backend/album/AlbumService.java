package es.jorgezarzuelo.eco_backend.album;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import es.jorgezarzuelo.eco_backend.album.dto.AlbumDetailDto;
import es.jorgezarzuelo.eco_backend.album.dto.AlbumListDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.common.EcoProperties;
import es.jorgezarzuelo.eco_backend.common.ResourceNotFoundException;
import es.jorgezarzuelo.eco_backend.track.Track;
import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDto;

@Service
public class AlbumService {

    
    private final EcoProperties ecoProperties;

    private final AlbumRepository albumRepository;

    public AlbumService(EcoProperties ecoProperties, AlbumRepository albumRepository) {
        this.ecoProperties = ecoProperties;
        this.albumRepository = albumRepository;
    }

    public List<AlbumListDto> getAllAlbums() {
        return albumRepository.findAll().stream()
                .map(album -> new AlbumListDto(album.getId(), album.getTitle(), album.getReleaseYear()))
                .toList();
    }

    public AlbumDetailDto getAlbumById(Long id) {
        return albumRepository.findById(id)
                .map(album -> new AlbumDetailDto(album.getId(), album.getTitle(), album.getReleaseYear(),
                        mapToAlbumArtist(album), mapToAlbumTracks(album.getTracks())))
                .orElseThrow(() -> new ResourceNotFoundException("Album", id));
    }

    public byte[] getAlbumCover(Long id) throws Exception {
        Album album = albumRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Album", id));

        Path coverFilePath = ecoProperties.storage().covers().resolve(album.getCoverFilePath());
        return Files.readAllBytes(coverFilePath);
    }

    private ArtistSummaryDto mapToAlbumArtist(Album album) {
        return new ArtistSummaryDto(album.getArtist().getId(), album.getArtist().getName());
    }

    private List<TrackSummaryDto> mapToAlbumTracks(List<Track> tracks) {
        return tracks.stream()
                .map(track -> new TrackSummaryDto(track.getId(), track.getTitle()))
                .toList();
    }

}
