package com.gym.controller;

import com.gym.exception.BusinessException;
import com.gym.pojo.Admin;
import com.gym.pojo.Member;
import com.gym.service.impl.AdminServiceImpl;
import com.gym.service.impl.EmployeeServiceImpl;
import com.gym.service.impl.EquipmentServiceImpl;
import com.gym.service.impl.MemberServiceImpl;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class ApiLoginController {

    private static final String SESSION_ADMIN = "admin";

    private final AdminServiceImpl adminService;
    private final EmployeeServiceImpl employeeService;
    private final EquipmentServiceImpl equipmentService;
    private final MemberServiceImpl memberService;

    public ApiLoginController(AdminServiceImpl adminService,
                              EmployeeServiceImpl employeeService,
                              EquipmentServiceImpl equipmentService,
                              MemberServiceImpl memberService) {
        this.adminService = adminService;
        this.employeeService = employeeService;
        this.equipmentService = equipmentService;
        this.memberService = memberService;
    }

    // ---------- 管理员登录 ----------
    @PostMapping("/adminLogin")
    public Map<String, Object> adminLogin(
            @RequestParam("adminAccount") Integer adminAccount,
            @RequestParam("adminPassword") String adminPassword,
            HttpSession session) {

        Admin admin = new Admin();
        admin.setAdminAccount(adminAccount);
        admin.setAdminPassword(adminPassword);

        Admin loggedIn = adminService.adminLogin(admin);
        if (loggedIn == null) {
            // 改造点1：账号或密码错误时抛出业务异常，状态码401
            throw new BusinessException("账号或密码有误", 401);
        }
        putAdminMainDataInSession(session, loggedIn);
        return singleSuccess();
    }

    // ---------- 会员登录 ----------
    @PostMapping("/userLogin")
    public Map<String, Object> userLogin(
            @RequestParam("memberAccount") Integer memberAccount,
            @RequestParam("memberPassword") String memberPassword,
            HttpSession session) {

        Member member = new Member();
        member.setMemberAccount(memberAccount);
        member.setMemberPassword(memberPassword);

        Member loggedIn = memberService.userLogin(member);
        if (loggedIn == null) {
            // 改造点2：同上，抛出401异常
            throw new BusinessException("账号或密码有误", 401);
        }
        session.setAttribute("user", loggedIn);
        return singleSuccess();
    }

    // ---------- 退出登录 ----------
    @PostMapping("/logout")
    public Map<String, Object> logout(HttpSession session) {
        session.invalidate();
        return singleSuccess();
    }

    // ---------- 管理员主页数据 ----------
    @GetMapping("/toAdminMain")
    public ResponseEntity<Map<String, Object>> toAdminMain(HttpSession session) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("memberTotal", session.getAttribute("memberTotal"));
        body.put("employeeTotal", session.getAttribute("employeeTotal"));
        body.put("humanTotal", session.getAttribute("humanTotal"));
        body.put("equipmentTotal", session.getAttribute("equipmentTotal"));
        return ResponseEntity.ok(body);
    }

    // ---------- 会员主页数据 ----------
    @GetMapping("/toUserMain")
    public ResponseEntity<Map<String, Object>> toUserMain(HttpSession session) {
        Map<String, Object> body = new HashMap<>();
        body.put("success", true);
        body.put("member", session.getAttribute("user"));
        return ResponseEntity.ok(body);
    }

    // ---------- 工具方法 ----------
    private static Map<String, Object> singleSuccess() {
        Map<String, Object> m = new HashMap<>();
        m.put("success", true);
        return m;
    }

    private void putAdminMainDataInSession(HttpSession session, Admin admin) {
        session.setAttribute(SESSION_ADMIN, admin);
        Integer memberTotal = memberService.selectTotalCount();
        Integer employeeTotal = employeeService.selectTotalCount();
        Integer equipmentTotal = equipmentService.selectTotalCount();
        int humanTotal = memberTotal + employeeTotal;
        session.setAttribute("memberTotal", memberTotal);
        session.setAttribute("employeeTotal", employeeTotal);
        session.setAttribute("humanTotal", humanTotal);
        session.setAttribute("equipmentTotal", equipmentTotal);
    }

    // ---------- 测试接口（可保留） ----------
    @PostMapping("/ping")
    public ResponseEntity<String> ping() {
        return ResponseEntity.ok("pong");
    }
}