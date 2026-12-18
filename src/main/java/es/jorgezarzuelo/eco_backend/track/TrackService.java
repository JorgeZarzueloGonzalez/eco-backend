package es.jorgezarzuelo.eco_backend.track;

import java.nio.file.Path;
import java.util.List;

import org.springframework.stereotype.Service;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.album.AlbumService;
import es.jorgezarzuelo.eco_backend.album.dto.AlbumSummaryDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.common.EcoProperties;
import es.jorgezarzuelo.eco_backend.common.ResourceNotFoundException;
import es.jorgezarzuelo.eco_backend.track.dto.TrackDetailDto;
import es.jorgezarzuelo.eco_backend.track.dto.TrackListDto;

@Service
public class TrackService {

    private final TrackRepository trackRepository;
    private final AlbumService albumService;
    private final EcoProperties ecoProperties;

    public TrackService(TrackRepository trackRepository, AlbumService albumService, EcoProperties ecoProperties) {
        this.trackRepository = trackRepository;
        this.albumService = albumService;
        this.ecoProperties = ecoProperties;
    }

    public List<TrackListDto> getAllTracks() {
        return trackRepository.findAll().stream()
                .map(track -> new TrackListDto(track.getId(), track.getTitle(), mapToArtistsSummary(track.getCredits())))
                .toList();
    }

    public TrackDetailDto getTrackById(Long id) {
        Track track = trackRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Track", id));
        return new TrackDetailDto(track.getId(), track.getTitle(), mapToArtistsSummary(track.getCredits()),
                mapToAlbumSummary(track.getAlbum()), track.getDurationSeconds());
    }

    public Path getAudioPath(Long id) {
        Track track = trackRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Track", id));
        return ecoProperties.storage().library().resolve(track.getFilePath());
    }

    public byte[] getTrackCover(Long id) throws Exception {
        Track track = trackRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Track", id));
        Album album = track.getAlbum();
        if (album == null || album.getCoverFilePath() == null) {
            throw new ResourceNotFoundException("Cover of Track", id);
        }
        return albumService.getAlbumCover(album.getId());
    }

    private List<ArtistSummaryDto> mapToArtistsSummary(List<TrackArtist> credits) {
        return credits.stream()
                .map(credit -> credit.getArtist())
                .map(artist -> new ArtistSummaryDto(artist.getId(), artist.getName()))
                .toList();
    }

    private AlbumSummaryDto mapToAlbumSummary(Album album) {
        return new AlbumSummaryDto(album.getId(), album.getTitle(), album.getReleaseYear(),
                new ArtistSummaryDto(album.getArtist().getId(), album.getArtist().getName()));
    }
}
