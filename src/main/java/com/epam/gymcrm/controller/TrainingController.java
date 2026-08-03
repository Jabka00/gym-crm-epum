package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.response.ListResponse;
import com.epam.gymcrm.dto.response.TrainingTypeResponse;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import com.epam.gymcrm.config.OpenApiConfig;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Validated
@RequiredArgsConstructor
@Tag(name = "Trainings")
@SecurityRequirement(name = OpenApiConfig.BASIC_AUTH)
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;

    @PostMapping("/trainings")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Add training")
    @APIResponse(responseCode = "200", description = "Training created")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainee or trainer not found")
    public void addTraining(
            @RequestBody @Valid AddTrainingRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        trainingService.createTraining(new Credentials(reqUsername, password), request);
    }

    @GetMapping("/training-types")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get all training types")
    @APIResponse(responseCode = "200", description = "Training types returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public ListResponse<TrainingTypeResponse> getAllTrainingTypes(
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return new ListResponse<>(
                trainingTypeService.getAllTrainingTypes(new Credentials(reqUsername, password))
        );
    }
}
