package com.emijusamuel.authenticate.service;

import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.emijusamuel.authenticate.entity.UserEntity;
import com.emijusamuel.authenticate.io.ProfileRequest;
import com.emijusamuel.authenticate.io.ProfileResponse;
import com.emijusamuel.authenticate.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProfileServiceImpl implements ProfileService{

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;


    @Override
    public ProfileResponse register(ProfileRequest request){
        UserEntity newProfile = convertToUserEntity(request);
        if(!userRepository.existsByEmail(request.getEmail())){
            newProfile = userRepository.save(newProfile);
            // emailService.sendWelcomeEmail(request.getEmail(), request.getName());
            return convertToProfileResponse(newProfile);
        }

        throw new ResponseStatusException(HttpStatus.CONFLICT, "This email already exists");
    }



    @Override
    public ProfileResponse getProfile(String email){
        UserEntity existingUser = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("user not found: "+email));
        return convertToProfileResponse(existingUser);
    }




    @Override
    public void sendResetOtp(String email){
        UserEntity existingEntity = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: "+email));

        // Generate 6 digit otp
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // calculate expiry time (current time + 10minutes in milliseconds)
        long expiryTime = System.currentTimeMillis() + (10 * 60 * 1000);

        // update the profile/user
        existingEntity.setResetOtp(otp);
        existingEntity.setResetOtpExpiredAt(expiryTime);

        // save into database
        userRepository.save(existingEntity);

        try{
            // TODO: send the reset otp email
            emailService.sendResetOtpEmail(existingEntity.getEmail(), otp);
        }catch(Exception ex){
            ex.printStackTrace();
            System.err.println("Email sending failed: " + ex.getMessage());
            throw new RuntimeException("Unable to send email: " + ex.getMessage(), ex);
        }

    }



    @Override
    public void resetPassword(String email, String otp, String newPassword){
        UserEntity existingUser = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: "+email));

        if(existingUser.getResetOtp() == null || !existingUser.getResetOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        if(existingUser.getResetOtpExpiredAt() < System.currentTimeMillis()){
            throw new RuntimeException("OTP expired");
        }

        existingUser.setPassword(passwordEncoder.encode(newPassword));
        existingUser.setResetOtp(null);
        existingUser.setResetOtpExpiredAt(0L);

        userRepository.save(existingUser);
    }

    


    @Override
    public void sendOtp(String email) {
        UserEntity existingUser = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: "+email));

        if(existingUser.getIsAccountVerified() != null && existingUser.getIsAccountVerified()){
            return;
        }

        // Generate 6 digit otp
        String otp = String.valueOf(ThreadLocalRandom.current().nextInt(100000, 1000000));

        // calculate expiry time (current time + 24 hours in milliseconds)
        long expiryTime = System.currentTimeMillis() + (24 *60 * 60 * 1000);

        // Update the user entity
        existingUser.setVerifyOtp(otp);
        existingUser.setVerifyOtpExpiredAt(expiryTime);

        // save the existing user to the database
        userRepository.save(existingUser);

        try{
            emailService.sendOtpEmail(existingUser.getEmail(), otp);
        }catch(Exception e){
            e.printStackTrace();
            System.err.println("Email sending failed: " + e.getMessage());
            throw new RuntimeException("Unable to send email: " + e.getMessage(), e);
        }

    }



    @Override
    public void verifyOtp(String email, String otp) {
        UserEntity existingUser = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("User not found: "+email));

        if(existingUser.getVerifyOtp() == null || !existingUser.getVerifyOtp().equals(otp)){
            throw new RuntimeException("Invalid OTP");
        }

        if(existingUser.getVerifyOtpExpiredAt() < System.currentTimeMillis()){
            throw new RuntimeException("OTP Expired");
        }

        existingUser.setIsAccountVerified(true);
        existingUser.setVerifyOtp(null);
        existingUser.setVerifyOtpExpiredAt(0L);

        userRepository.save(existingUser);
    }



    // @Override
    // public String getLoggedInUserId(String email) {
    //     UserEntity existingUser = userRepository.findByEmail(email)
    //     .orElseThrow(() -> new UsernameNotFoundException("User not found: "+email));
    //     return existingUser.getUserId();
    // }



    private ProfileResponse convertToProfileResponse(UserEntity newProfile){
        return ProfileResponse.builder()
        .name(newProfile.getName())
        .email(newProfile.getEmail())
        .userId(newProfile.getUserId())
        .isAccountVerified(newProfile.getIsAccountVerified())
        .build();
    }

    private UserEntity convertToUserEntity(ProfileRequest request){
        return UserEntity.builder()
        .email(request.getEmail())
        .userId(UUID.randomUUID().toString())
        .name(request.getName())
        .password(passwordEncoder.encode(request.getPassword()))
        .isAccountVerified(false)
        .resetOtpExpiredAt(0L)
        .verifyOtp(null)
        .verifyOtpExpiredAt(0L)
        .resetOtp(null)
        .build();

    }

}
