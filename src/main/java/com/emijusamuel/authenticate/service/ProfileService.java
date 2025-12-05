package com.emijusamuel.authenticate.service;

import com.emijusamuel.authenticate.io.ProfileRequest;
import com.emijusamuel.authenticate.io.ProfileResponse;

public interface ProfileService {

    ProfileResponse register(ProfileRequest request);

    ProfileResponse getProfile(String email);

    void sendResetOtp(String email);

    void resetPassword(String email, String otp, String newPassword);

    void sendOtp(String email);

    void verifyOtp(String email, String otp);

    // String getLoggedInUserId(String email);

}
