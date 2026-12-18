package es.jorgezarzuelo.eco_backend.artist;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import es.jorgezarzuelo.eco_backend.album.Album;
import es.jorgezarzuelo.eco_backend.album.dto.AlbumArtistDto;
import es.jorgezarzuelo.eco_backend.album.dto.AlbumSummaryDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistDetailDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistListDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.common.ResourceNotFoundException;
import es.jorgezarzuelo.eco_backend.track.Track;
import es.jorgezarzuelo.eco_backend.track.TrackArtist;
import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDetailDto;
import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDto;

@Service
public class ArtistService {

        private final ArtistRepository artistRepository;

        public ArtistService(ArtistRepository artistRepository) {
                this.artistRepository = artistRepository;
        }

        public List<ArtistListDto> getAllArtists() {
                return artistRepository.findAll().stream()
                                .map(artist -> new ArtistListDto(artist.getId(), artist.getName())).toList();
        }

        public ArtistDetailDto getArtistById(Long id) {
                return artistRepository.findById(id)
                                .map(artist -> new ArtistDetailDto(artist.getId(), artist.getName(),
                                                mapToArtistAlbums(artist.getAlbums()),
                                                mapToArtistCollaborationTracks(artist.getId(), artist.getCredits())))
                                .orElseThrow(() -> new ResourceNotFoundException("Artist", id));
        }

        private List<TrackSummaryDetailDto> mapToArtistCollaborationTracks(Long artistId, List<TrackArtist> credits) {
                return credits.stream()
                                .map(credit -> credit.getTrack())
                                // Solo canciones donde participa pero el album no es suyo
                                .filter(track -> track.getAlbum() != null
                                                && track.getAlbum().getArtist() != null
                                                && !track.getAlbum().getArtist().getId().equals(artistId))
                                // Deduplicar por track.id manteniendo orden
                                .collect(Collectors.toMap(
                                                track -> track.getId(),
                                                track -> new TrackSummaryDetailDto(
                                                                track.getId(),
                                                                track.getTitle(),
                                                                mapToTrackAlbum(track)),
                                                (first, second) -> first,
                                                () -> new LinkedHashMap<>()))
                                .values()
                                .stream()
                                .toList();
        }

        private AlbumSummaryDto mapToTrackAlbum(Track track) {
                return new AlbumSummaryDto(track.getAlbum().getId(), track.getAlbum().getTitle(),
                                track.getAlbum().getReleaseYear(), mapToAlbumArtist(track.getAlbum()));
        }

        private ArtistSummaryDto mapToAlbumArtist(Album album) {
                return new ArtistSummaryDto(album.getArtist().getId(), album.getArtist().getName());
        }

        private List<TrackSummaryDto> mapToArtistTracks(List<Track> tracks) {
                return tracks.stream()
                                .map(track -> new TrackSummaryDto(track.getId(), track.getTitle()))
                                .toList();
        }

        private List<AlbumArtistDto> mapToArtistAlbums(List<Album> albums) {
                return albums.stream()
                                .map(album -> new AlbumArtistDto(album.getId(), album.getTitle(),
                                                album.getReleaseYear(),
                                                mapToArtistTracks(album.getTracks())))
                                .toList();
        }
}
