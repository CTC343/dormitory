package com.example.springboot.service.dto;

import com.example.springboot.entity.*;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthenticatedUserResponse {
    private String username;
    private String name;
    private Integer age;
    private String gender;
    private String phoneNum;
    private String email;
    private String avatar;
    private Integer dormBuildId;

    public static AuthenticatedUserResponse from(Object a) {
        if (a instanceof com.example.springboot.entity.MaintenanceWorker) {
            com.example.springboot.entity.MaintenanceWorker b =
                    (com.example.springboot.entity.MaintenanceWorker) a;
            return new AuthenticatedUserResponse(
                    b.getUsername(), b.getName(), null, null, b.getPhoneNum(), null, null, null);
        }
        if (a instanceof Student) {
            Student c = (Student) a;
            return new AuthenticatedUserResponse(
                    c.getUsername(),
                    c.getName(),
                    c.getAge(),
                    c.getGender(),
                    c.getPhoneNum(),
                    c.getEmail(),
                    c.getAvatar(),
                    null);
        }
        if (a instanceof DormManager) {
            DormManager d = (DormManager) a;
            return new AuthenticatedUserResponse(
                    d.getUsername(),
                    d.getName(),
                    d.getAge(),
                    d.getGender(),
                    d.getPhoneNum(),
                    d.getEmail(),
                    d.getAvatar(),
                    d.getDormBuildId());
        }
        if (a instanceof Admin) {
            Admin e = (Admin) a;
            return new AuthenticatedUserResponse(
                    e.getUsername(),
                    e.getName(),
                    e.getAge(),
                    e.getGender(),
                    e.getPhoneNum(),
                    e.getEmail(),
                    e.getAvatar(),
                    null);
        }
        throw new IllegalArgumentException("不支持的用户类型");
    }
}
