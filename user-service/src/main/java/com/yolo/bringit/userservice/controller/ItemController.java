package com.yolo.bringit.userservice.controller;

import com.yolo.bringit.userservice.dto.ResponseDto;
import com.yolo.bringit.userservice.dto.item.ItemResponseDto;
import com.yolo.bringit.userservice.service.item.ItemService;
import com.yolo.bringit.userservice.util.ResponseHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping(value = "/items")
public class ItemController {
    private final ItemService itemService;
    private final ResponseHandler responseHandler;

    //    @Operation(summary = "아이템 저장", description = "아이템을 저장합니다.")
//    @PostMapping
//    public ResponseEntity<?> createItem(@RequestBody ItemRequestDto.CreateItem createItemDto) {
//        try {
//            Item item = itemService.createItem(createItemDto);
//
//            return responseDto.success(ItemResponseDto.ItemInfo.builder()
//                    .itemUid(item.getItemUid())
//                    .name(item.getName())
//                    .cost(item.getCost())
//                    .build());
//        } catch (Exception e) {
//            return responseDto.fail("server error", HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//    }

    @GetMapping
    public ResponseEntity<?> getItems(@RequestParam String kind) {
        try {
            List<ItemResponseDto.ItemInfo> items = itemService.getItems(kind);

            if (items.isEmpty()) {
                return responseHandler.fail("아이템이 존재하지 않습니다.", HttpStatus.NOT_FOUND);
            }

            return responseHandler.success(items);
        } catch (Exception e) {
            log.error("아이템 조회 중 예외 발생", e);
            return responseHandler.fail("아이템 조회 실패", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
