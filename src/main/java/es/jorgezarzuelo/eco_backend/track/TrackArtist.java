package es.jorgezarzuelo.eco_backend.track;

import es.jorgezarzuelo.eco_backend.artist.Artist;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.MapsId;
import jakarta.persistence.Table;

@Entity
@Table(name = "track_artist")
public class TrackArtist {

    @EmbeddedId
    private TrackArtistId id;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("trackId")
    @JoinColumn(name = "track_id")
    private Track track;

    @ManyToOne(fetch = FetchType.LAZY)
    @MapsId("artistId")
    @JoinColumn(name = "artist_id")
    private Artist artist;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private ArtistRole role;

    @Column(nullable = false)
    private int position;

    protected TrackArtist() {
    }

    public TrackArtist(Track track, Artist artist, ArtistRole role, int position) {
        this.track = track;
        this.artist = artist;
        this.role = role;
        this.position = position;
        this.id = new TrackArtistId(null, null); 
    }

    public TrackArtistId getId() {
        return id;
    }

    public Track getTrack() {
        return track;
    }

    public Artist getArtist() {
        return artist;
    }
    
    public ArtistRole getRole() {
        return role;
    }

    public void setRole(ArtistRole role) {
        this.role = role;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

}
