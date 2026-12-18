package es.jorgezarzuelo.eco_backend.album.dto;

import es.jorgezarzuelo.eco_backend.artist.dto.ArtistSummaryDto;

public record AlbumSummaryDto(
        Long id,
        String title,
        Integer releaseYear,
        ArtistSummaryDto artist) {
}
