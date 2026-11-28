package com.parkgrid.billing;

import java.math.BigDecimal; import java.math.RoundingMode; import java.time.Duration; import java.time.Instant; import java.util.Map;
import org.springframework.boot.*; import org.springframework.boot.autoconfigure.SpringBootApplication; import org.springframework.web.bind.annotation.*;

@SpringBootApplication
public class BillingApplication { public static void main(String[] args){SpringApplication.run(BillingApplication.class,args);}

 @RestController static class InfoController {
  @GetMapping("/") Map<String,String> info() { return Map.of("service","billing-service","status","UP","port","8084","description","ParkGrid Billing Service","endpoints","POST /api/billing/calculate"); }
 }

 @RestController @RequestMapping("/api/billing") static class BillingController {
  @GetMapping("") Map<String,String> apiInfo() { return Map.of("service","billing-service","status","UP","port","8084","description","ParkGrid Billing Service","endpoints","POST /api/billing/calculate"); }
  @PostMapping("/calculate") Map<String,Object> calculate(@RequestBody ChargeRequest r){long minutes=Math.max(30,Duration.between(r.entryTime(),r.exitTime()).toMinutes()); BigDecimal amount=BigDecimal.valueOf(4.50).add(BigDecimal.valueOf(Math.max(0,minutes-30)).divide(BigDecimal.valueOf(60),2,RoundingMode.UP).multiply(BigDecimal.valueOf(3.25))).setScale(2,RoundingMode.HALF_UP); return Map.of("minutes",minutes,"amount",amount,"currency","USD");}
 }
 record ChargeRequest(Instant entryTime,Instant exitTime) {}
}
