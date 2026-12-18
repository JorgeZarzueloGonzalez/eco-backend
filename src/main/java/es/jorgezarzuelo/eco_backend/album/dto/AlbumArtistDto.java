package es.jorgezarzuelo.eco_backend.album.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDto;

public record AlbumArtistDto(
        Long id,
        String title,
        Integer releaseYear,
        List<TrackSummaryDto> tracks) {
}
