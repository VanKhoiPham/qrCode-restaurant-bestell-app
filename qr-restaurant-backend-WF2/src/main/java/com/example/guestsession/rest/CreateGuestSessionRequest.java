package com.example.guestsession.rest;

import jakarta.validation.constraints.Size;

public class CreateGuestSessionRequest {
    @Size(max = 50) public String nickname;
}
