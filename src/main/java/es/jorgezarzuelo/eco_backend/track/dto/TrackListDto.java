package es.jorgezarzuelo.eco_backend.track.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;

public record TrackListDto(
        Long id,
        String title,
        List<ArtistSummaryDto> artists) {
}
