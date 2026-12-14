package es.jorgezarzuelo.eco_backend.artist;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtistRepository extends JpaRepository<Artist, Long> {

    boolean existsByNameIgnoreCase(String name);

    Optional<Artist> findByNameIgnoreCase(String name);
    
} 
