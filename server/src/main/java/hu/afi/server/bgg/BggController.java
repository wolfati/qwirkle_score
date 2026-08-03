package hu.afi.server.bgg;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@Validated @RestController @RequestMapping("/api/v1/bgg")
public class BggController {
    private final BggService service; public BggController(BggService service){this.service=service;}
    @GetMapping("/plays") public Map<String,Object> plays(@RequestParam @Size(min=1,max=64) @Pattern(regexp="[A-Za-z0-9_-]+") String username){return Map.of("plays",service.plays(username));}
}
