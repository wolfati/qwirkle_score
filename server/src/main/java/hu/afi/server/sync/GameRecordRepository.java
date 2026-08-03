package hu.afi.server.sync;

import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GameRecordRepository extends JpaRepository<GameRecord, Long> {
    Optional<GameRecord> findByOwnerIdAndGameUuid(UUID ownerId, String gameUuid);
    List<GameRecord> findByOwnerIdAndUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(UUID ownerId, Instant updatedAt);
}
