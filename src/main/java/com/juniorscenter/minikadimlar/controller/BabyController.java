package com.juniorscenter.minikadimlar.controller;

import com.juniorscenter.minikadimlar.service.abstracts.BabyService;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.AddBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.AddBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.GetBabyResponse;
import com.juniorscenter.minikadimlar.service.dtos.requests.baby.UpdateBabyRequest;
import com.juniorscenter.minikadimlar.service.dtos.responses.baby.UpdateBabyResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/baby")
public class BabyController {
    private final BabyService babyService;

    public BabyController(BabyService babyService) {
        this.babyService = babyService;
    }

    @PostMapping("/addBaby")
    public ResponseEntity<AddBabyResponse> addBaby(@RequestBody AddBabyRequest request){
        AddBabyResponse response = babyService.addBaby(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/getById/{id}")
    public ResponseEntity<GetBabyResponse> getById(@PathVariable Long id){
        GetBabyResponse response = babyService.getById(id);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<GetBabyResponse>> getByUserId(@PathVariable Long userId) {
        List<GetBabyResponse> responses = babyService.getByUserId(userId);
        return new ResponseEntity<>(responses, HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UpdateBabyResponse> updateBaby(@PathVariable Long id, @RequestBody UpdateBabyRequest request) {
        UpdateBabyResponse response = babyService.updateBaby(id, request);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

}
