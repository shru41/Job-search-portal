//package com.youtube.jwt.service;
//
//import com.youtube.jwt.dao.RoleDao;
//import com.youtube.jwt.dao.UserDao;
//import com.youtube.jwt.entity.Role;
//import com.youtube.jwt.entity.User;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import java.util.HashSet;
//import java.util.Set;
//
//@Service
//public class UserService {
//
//    @Autowired
//    private UserDao userDao;
//
//    @Autowired
//    private RoleDao roleDao;
//
//    @Autowired
//    private PasswordEncoder passwordEncoder;
//
//    public void initRoleAndUser() {
//
//        Role adminRole = new Role();
//        adminRole.setRoleName("Admin");
//        adminRole.setRoleDescription("Admin role");
//        roleDao.save(adminRole);
//
//        Role userRole = new Role();
//        userRole.setRoleName("User");
//        userRole.setRoleDescription("Default role for newly created record");
//        roleDao.save(userRole);
//
//        User adminUser = new User();
//        adminUser.setUserName("admin123");
//        adminUser.setUserPassword(getEncodedPassword("admin@pass"));
//        adminUser.setUserFirstName("admin");
//        adminUser.setUserLastName("admin");
//        Set<Role> adminRoles = new HashSet<>();
//        adminRoles.add(adminRole);
//        adminUser.setRole(adminRoles);
//        userDao.save(adminUser);
//
////        User user = new User();
////        user.setUserName("raj123");
////        user.setUserPassword(getEncodedPassword("raj@123"));
////        user.setUserFirstName("raj");
////        user.setUserLastName("sharma");
////        Set<Role> userRoles = new HashSet<>();
////        userRoles.add(userRole);
////        user.setRole(userRoles);
////        userDao.save(user);
//    }
//
//    public User registerNewUser(User user) {
//        Role role = roleDao.findById("User").get();
//        Set<Role> userRoles = new HashSet<>();
//        userRoles.add(role);
//        user.setRole(userRoles);
//        user.setUserPassword(getEncodedPassword(user.getUserPassword()));
//
//        return userDao.save(user);
//    }
//
//    public String getEncodedPassword(String password) {
//        return passwordEncoder.encode(password);
//    }
//}
package com.youtube.jwt.service;

import com.youtube.jwt.dao.RoleDao;
import com.youtube.jwt.dao.UserDao;
import com.youtube.jwt.entity.Role;
import com.youtube.jwt.entity.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
public class UserService {

    @Autowired
    private UserDao userDao;

    @Autowired
    private RoleDao roleDao;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public void initRoleAndUser() {
        // Create roles if not already present
        Role employerRole = new Role();
        employerRole.setRoleName("Employer");
        employerRole.setRoleDescription("Employer role");
        roleDao.save(employerRole);

        Role jobSeekerRole = new Role();
        jobSeekerRole.setRoleName("JobSeeker");
        jobSeekerRole.setRoleDescription("Job Seeker role");
        roleDao.save(jobSeekerRole);

        Role adminRole = new Role();
        adminRole.setRoleName("Admin");
        adminRole.setRoleDescription("Administrative role");
        roleDao.save(adminRole);

       
        User employerAdmin = new User();
        employerAdmin.setUserName("employerAdmin");
        employerAdmin.setUserPassword(getEncodedPassword("securePass123"));
        employerAdmin.setUserFirstName("Shruti");
        employerAdmin.setUserLastName("Patel");
        employerAdmin.setUserType("Employer");

        Set<Role> roles = new HashSet<>();
        roles.add(employerRole);
        roles.add(adminRole);
        employerAdmin.setRole(roles);

        userDao.save(employerAdmin);
    }

    public User registerNewUser(User user) {
        Set<Role> userRoles = new HashSet<>();

        if ("EmployerAdmin".equalsIgnoreCase(user.getUserType())) {
            userRoles.add(roleDao.findById("Employer").orElseThrow());
            userRoles.add(roleDao.findById("Admin").orElseThrow());
        } else {
            userRoles.add(roleDao.findById(user.getUserType()).orElseThrow());
        }

        user.setRole(userRoles);
        user.setUserPassword(getEncodedPassword(user.getUserPassword()));
        return userDao.save(user);
    }
    public String getEncodedPassword(String password) {
        return passwordEncoder.encode(password);
    }
}