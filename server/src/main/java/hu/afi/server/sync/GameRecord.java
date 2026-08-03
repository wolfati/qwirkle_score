package hu.afi.server.sync;

import hu.afi.server.user.AppUser;
import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="game_records", uniqueConstraints=@UniqueConstraint(name="uk_game_owner_uuid", columnNames={"owner_id","game_uuid"}), indexes=@Index(name="idx_game_owner_updated", columnList="owner_id,updated_at"))
public class GameRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="owner_id") private AppUser owner;
    @Column(name="game_uuid", nullable=false, length=36) private String gameUuid;
    @Column(nullable=false, columnDefinition="text") private String payload;
    @Column(name="server_version", nullable=false) private long serverVersion;
    @Column(name="updated_at", nullable=false) private Instant updatedAt;
    @Column(nullable=false) private boolean deleted;
    public Long getId(){return id;} public AppUser getOwner(){return owner;} public void setOwner(AppUser v){owner=v;}
    public String getGameUuid(){return gameUuid;} public void setGameUuid(String v){gameUuid=v;}
    public String getPayload(){return payload;} public void setPayload(String v){payload=v;}
    public long getServerVersion(){return serverVersion;} public void setServerVersion(long v){serverVersion=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
    public boolean isDeleted(){return deleted;} public void setDeleted(boolean v){deleted=v;}
}
