package es.jorgezarzuelo.eco_backend.album.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;
import es.jorgezarzuelo.eco_backend.track.dto.TrackSummaryDto;

public record AlbumDetailDto(
        Long id,
        String title,
        Integer releaseYear,
        ArtistSummaryDto artist,
        List<TrackSummaryDto> tracks) {
}
