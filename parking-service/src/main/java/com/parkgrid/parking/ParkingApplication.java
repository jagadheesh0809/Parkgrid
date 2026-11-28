package com.parkgrid.parking;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.persistence.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class ParkingApplication {
  private static final byte[] KEY = signingKey();
  public static void main(String[] args) { SpringApplication.run(ParkingApplication.class,args); }
  private static byte[] signingKey() {
    String secret = System.getenv("PARKGRID_JWT_SECRET");
    if (secret == null || secret.getBytes(StandardCharsets.UTF_8).length < 32) {
      throw new IllegalStateException("PARKGRID_JWT_SECRET must be set to at least 32 bytes");
    }
    return secret.getBytes(StandardCharsets.UTF_8);
  }
  @Entity static class Zone { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id; String name; String address; int capacity; int occupied; Double latitude; Double longitude;
    Zone() {} Zone(String n,String a,int c,int o,double lat,double lon){name=n;address=a;capacity=c;occupied=o;latitude=lat;longitude=lon;} public Long getId(){return id;} public String getName(){return name;} public String getAddress(){return address;} public int getCapacity(){return capacity;} public int getOccupied(){return occupied;} public Double getLatitude(){return latitude;} public Double getLongitude(){return longitude;} void locate(double lat,double lon){latitude=lat;longitude=lon;} }
  @RestController static class InfoController {
    @GetMapping("/") Map<String, String> info() {
      return Map.of("service", "parking-service", "status", "UP", "port", "8082",
        "description", "ParkGrid Parking Zones Service",
        "endpoints", "/api/parking/zones, /api/parking/availability");
    }
  }
  @RestController @RequestMapping("/api/parking") static class ParkingController {
    private final ZoneRepository repo; ParkingController(ZoneRepository r){repo=r;}
    @GetMapping("/zones") List<Zone> zones(){return repo.findAll();}
    @PostMapping("/zones") Zone create(@RequestHeader("Authorization") String authorization,@RequestBody Zone zone){Claims claims=claims(authorization);if(!"ADMIN".equals(claims.get("role",String.class)))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"Admin access required");if(zone.getName()==null||zone.getName().isBlank()||zone.getCapacity()<=0||zone.getOccupied()<0||zone.getOccupied()>zone.getCapacity())throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST,"Provide a valid zone name, capacity, and occupancy");return repo.save(zone);}
    @GetMapping("/availability") Map<String,Object> availability(){var zones=repo.findAll(); return Map.of("zones",zones,"totalCapacity",zones.stream().mapToInt(Zone::getCapacity).sum(),"totalOccupied",zones.stream().mapToInt(Zone::getOccupied).sum());}
  }
  static Claims claims(String authorization){try{if(authorization==null||!authorization.startsWith("Bearer "))throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Login required");return Jwts.parser().verifyWith(Keys.hmacShaKeyFor(KEY)).build().parseSignedClaims(authorization.substring(7)).getPayload();}catch(org.springframework.web.server.ResponseStatusException error){throw error;}catch(Exception error){throw new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.UNAUTHORIZED,"Login required");}}
  @org.springframework.context.annotation.Configuration static class Seed { @Bean CommandLineRunner seed(ZoneRepository r){return a->{if(r.count()==0){r.save(new Zone("North Atrium","12 Market Street",180,126,40.7128,-74.0060));r.save(new Zone("Civic Garage","8 Central Avenue",320,198,40.7161,-74.0012));r.save(new Zone("West Campus","44 Innovation Drive",240,92,40.7098,-74.0115));}else{backfill(r,"North Atrium",40.7128,-74.0060);backfill(r,"Civic Garage",40.7161,-74.0012);backfill(r,"West Campus",40.7098,-74.0115);}};} void backfill(ZoneRepository r,String name,double lat,double lon){r.findAll().stream().filter(zone->zone.getName().equals(name)&&(zone.getLatitude()==null||zone.getLongitude()==null||zone.getLatitude()==0||zone.getLongitude()==0)).findFirst().ifPresent(zone->{zone.locate(lat,lon);r.save(zone);});} }
}
interface ZoneRepository extends JpaRepository<ParkingApplication.Zone,Long> {}
