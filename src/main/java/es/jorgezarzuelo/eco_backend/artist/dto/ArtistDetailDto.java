package es.jorgezarzuelo.eco_backend.artist.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.album.dto.AlbumArtistDto;
import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDetailDto;

public record ArtistDetailDto(
        Long id,
        String name,
        List<AlbumArtistDto> ownAlbums,
        List<TrackSummaryDetailDto> collaborationTracks) {
}
