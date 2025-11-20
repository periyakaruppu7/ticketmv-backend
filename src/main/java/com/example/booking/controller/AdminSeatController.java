package com.example.booking.controller;

import com.example.booking.entity.Screen;
import com.example.booking.entity.Seat;
import com.example.booking.entity.SeatType;
import com.example.booking.repository.ScreenRepository;
import com.example.booking.repository.SeatRepository;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin/seats")
public class AdminSeatController {

    private final SeatRepository seatRepo;
    private final ScreenRepository screenRepo;

    public AdminSeatController(SeatRepository seatRepo, ScreenRepository screenRepo) {
        this.seatRepo = seatRepo;
        this.screenRepo = screenRepo;
    }

    // ----------------------------
    // GET ALL SEATS FOR A SCREEN
    // ----------------------------
    @GetMapping("/screen/{screenId}")
    public List<Seat> listByScreen(@PathVariable Long screenId) {
        return seatRepo.findByScreenId(screenId);
    }

    // ----------------------------
    // CREATE SEAT (JSON)
    // ----------------------------
    @PostMapping
    public ResponseEntity<?> createSeat(@RequestBody Map<String, Object> body) {

        Long screenId = Long.valueOf(body.get("screenId").toString());
        Screen screen = screenRepo.findById(screenId)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        Seat seat = Seat.builder()
                .screen(screen)
                .seatCode(body.get("seatCode").toString())
                .rowNo((Integer) body.get("rowNo"))
                .colNo((Integer) body.get("colNo"))
                .seatType(SeatType.valueOf(body.get("seatType").toString()))
                .price((Integer) body.get("price"))
                .build();

        return ResponseEntity.ok(seatRepo.save(seat));
    }

    // ----------------------------
    // AUTO-GENERATE SEATS (JSON)
    // ----------------------------
    @PostMapping("/generate")
    public ResponseEntity<?> autoGenerate(@RequestBody Map<String, Object> body) {

        Long screenId = Long.valueOf(body.get("screenId").toString());
        Integer rows = (Integer) body.get("rows");
        Integer cols = (Integer) body.get("cols");

        Screen screen = screenRepo.findById(screenId)
                .orElseThrow(() -> new RuntimeException("Screen not found"));

        // remove old seats
        seatRepo.deleteAll(seatRepo.findByScreenId(screenId));

        for (int r = 1; r <= rows; r++) {
            for (int c = 1; c <= cols; c++) {

                String seatCode = "" + (char) ('A' + (r - 1)) + c;
                SeatType type = (r <= 2) ? SeatType.VIP : SeatType.NORMAL;
                int price = (type == SeatType.VIP) ? 250 : 150;

                Seat seat = Seat.builder()
                        .screen(screen)
                        .seatCode(seatCode)
                        .rowNo(r)
                        .colNo(c)
                        .seatType(type)
                        .price(price)
                        .build();

                seatRepo.save(seat);
            }
        }

        return ResponseEntity.ok("Seat layout generated successfully");
    }

    // ----------------------------
    // UPDATE SEAT (JSON)
    // ----------------------------
    @PutMapping("/{seatId}")
    public ResponseEntity<?> updateSeat(@PathVariable Long seatId, @RequestBody Seat updated) {

        Seat s = seatRepo.findById(seatId)
                .orElseThrow(() -> new RuntimeException("Seat not found"));

        s.setSeatCode(updated.getSeatCode());
        s.setRowNo(updated.getRowNo());
        s.setColNo(updated.getColNo());
        s.setSeatType(updated.getSeatType());
        s.setPrice(updated.getPrice());

        return ResponseEntity.ok(seatRepo.save(s));
    }

    // ----------------------------
    // DELETE SEAT
    // ----------------------------
    @DeleteMapping("/{seatId}")
    public ResponseEntity<?> deleteSeat(@PathVariable Long seatId) {
        seatRepo.deleteById(seatId);
        return ResponseEntity.ok("Seat deleted");
    }
}
