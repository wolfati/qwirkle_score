package hu.afi.server.bgg;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;
import org.w3c.dom.*;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class BggService {
    public record Player(String name,int score,boolean winner) {}
    public record Play(long id,long dateEpoch,List<Player> players) {}
    private record CacheEntry(Instant expires,List<Play> plays) {}
    private final RestClient client; private final String token; private final Map<String,CacheEntry> cache=new ConcurrentHashMap<>(); private final Map<String,Instant> lastCalls=new ConcurrentHashMap<>();
    public BggService(RestClient.Builder builder,@Value("${app.bgg.application-token:}") String token){this.client=builder.baseUrl("https://boardgamegeek.com").build();this.token=token;}
    public List<Play> plays(String username) {
        String key=username.toLowerCase(Locale.ROOT); CacheEntry hit=cache.get(key); if(hit!=null&&hit.expires().isAfter(Instant.now())) return hit.plays();
        if(token.isBlank()) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"BGG application token is not configured");
        Instant previous=lastCalls.put(key,Instant.now()); if(previous!=null&&previous.plusSeconds(5).isAfter(Instant.now())) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS,"Please retry later");
        String xml=client.get().uri(uri->uri.path("/xmlapi2/plays").queryParam("username",username).queryParam("id",25669).queryParam("type","thing").build())
                .header(HttpHeaders.AUTHORIZATION,"Bearer "+token).retrieve().body(String.class);
        List<Play> parsed=parse(xml); cache.put(key,new CacheEntry(Instant.now().plusSeconds(600),parsed)); return parsed;
    }
    static List<Play> parse(String xml) {
        try { DocumentBuilderFactory f=DocumentBuilderFactory.newInstance(); f.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true); f.setFeature("http://xml.org/sax/features/external-general-entities",false); f.setFeature("http://xml.org/sax/features/external-parameter-entities",false); f.setXIncludeAware(false); f.setExpandEntityReferences(false);
            Document document=f.newDocumentBuilder().parse(new InputSource(new StringReader(xml))); NodeList nodes=document.getElementsByTagName("play"); List<Play> result=new ArrayList<>();
            for(int i=0;i<nodes.getLength();i++){Element e=(Element)nodes.item(i); long id=Long.parseLong(e.getAttribute("id")); LocalDate date=LocalDate.parse(e.getAttribute("date"),DateTimeFormatter.ISO_LOCAL_DATE); List<Player> players=new ArrayList<>(); NodeList pn=e.getElementsByTagName("player");
                for(int j=0;j<pn.getLength();j++){Element p=(Element)pn.item(j); String name=p.getAttribute("name"); if(name.isBlank())name=p.getAttribute("username"); int score;try{score=Integer.parseInt(p.getAttribute("score"));}catch(Exception ignored){score=0;} players.add(new Player(name,score,"1".equals(p.getAttribute("win"))));}
                result.add(new Play(id,date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),players));}
            return result;
        } catch(Exception ex){throw new ResponseStatusException(HttpStatus.BAD_GATEWAY,"Invalid BGG response",ex);}
    }
}
