//package com.example.dto.response;
//
//import com.example.entity.GuestSession;
//import java.time.LocalDateTime;
//
//public record GuestSessionResponse(
//        // TODO giải thích tại sao dùng record và from
//        Long id,
//        Long tableId,
//        String tableCode,
//        String nickname,
//        boolean active,
//        LocalDateTime createdAt
//) {
//    public static GuestSessionResponse from(GuestSession gs) {
//        return new GuestSessionResponse(
//                gs.id,
//                gs.table.id,
//                gs.table.code,
//                gs.nickname,
//                gs.active,
//                gs.createdAt
//        );
//    }
//}
