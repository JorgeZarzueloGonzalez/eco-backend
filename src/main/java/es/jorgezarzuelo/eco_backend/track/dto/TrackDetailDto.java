package es.jorgezarzuelo.eco_backend.track.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.album.dto.AlbumSummaryDto;
import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;

public record TrackDetailDto(
        Long id,
        String title,
        List<ArtistSummaryDto> artists,
        AlbumSummaryDto album,
        int duration) {
}
