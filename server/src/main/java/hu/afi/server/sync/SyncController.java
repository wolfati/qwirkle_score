package hu.afi.server.sync;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import hu.afi.server.user.AppUser;
import hu.afi.server.user.AppUserRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController @RequestMapping("/api/v1/sync")
public class SyncController {
    public record PushRequest(@NotNull List<JsonNode> games) {}
    private final GameRecordRepository records; private final AppUserRepository users; private final ObjectMapper mapper;
    public SyncController(GameRecordRepository records, AppUserRepository users, ObjectMapper mapper) { this.records=records; this.users=users; this.mapper=mapper; }
    @PostMapping("/push") @Transactional
    public Map<String,Object> push(@Valid @RequestBody PushRequest request, Authentication auth) {
        UUID userId=UUID.fromString(auth.getName()); AppUser owner=users.getReferenceById(userId); List<Map<String,Object>> accepted=new ArrayList<>(); List<Map<String,Object>> conflicts=new ArrayList<>();
        for(JsonNode incoming:request.games()) {
            String id=incoming.path("id").asText(); long base=incoming.path("baseVersion").asLong(0); Optional<GameRecord> current=records.findByOwnerIdAndGameUuid(userId,id);
            if(current.isPresent() && current.get().getServerVersion()!=base) { conflicts.add(Map.of("id",id,"serverGame",payload(current.get()))); continue; }
            GameRecord record=current.orElseGet(GameRecord::new); record.setOwner(owner); record.setGameUuid(id); record.setServerVersion(current.map(GameRecord::getServerVersion).orElse(0L)+1); record.setUpdatedAt(Instant.now()); record.setDeleted(incoming.path("deleted").asBoolean(false));
            ObjectNode copy=incoming.deepCopy(); copy.remove("baseVersion"); copy.put("serverVersion",record.getServerVersion()); record.setPayload(copy.toString()); records.save(record);
            accepted.add(Map.of("id",id,"serverVersion",record.getServerVersion()));
        }
        return Map.of("accepted",accepted,"conflicts",conflicts);
    }
    @GetMapping("/pull") @Transactional(readOnly=true)
    public Map<String,Object> pull(@RequestParam(defaultValue="0") long cursor, Authentication auth) {
        UUID userId=UUID.fromString(auth.getName()); List<JsonNode> games=records.findByOwnerIdAndUpdatedAtGreaterThanEqualOrderByUpdatedAtAsc(userId,Instant.ofEpochMilli(Math.max(0,cursor))).stream().map(this::payload).toList();
        return Map.of("games",games,"nextCursor",System.currentTimeMillis());
    }
    private JsonNode payload(GameRecord record) { try { ObjectNode node=(ObjectNode)mapper.readTree(record.getPayload()); node.put("serverVersion",record.getServerVersion()); node.put("deleted",record.isDeleted()); return node; } catch(Exception ex){throw new IllegalStateException("Stored game JSON is invalid",ex);} }
}
