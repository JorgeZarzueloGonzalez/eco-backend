package es.jorgezarzuelo.eco_backend.track.dto;

import es.jorgezarzuelo.eco_backend.album.dto.AlbumSummaryDto;

public record TrackSummaryDetailDto(
        Long id,
        String title,
        AlbumSummaryDto album) {
}
