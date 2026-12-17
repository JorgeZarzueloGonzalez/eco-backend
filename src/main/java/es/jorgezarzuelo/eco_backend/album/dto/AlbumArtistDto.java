package es.jorgezarzuelo.eco_backend.album.dto;

import java.util.List;

import es.jorgezarzuelo.eco_backend.track.dto.SongSummaryDto;

public record AlbumArtistDto(
        Long id,
        String title,
        int releaseYear,
        List<SongSummaryDto> songs) {
}
