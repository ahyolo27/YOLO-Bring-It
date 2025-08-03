package com.yolo.bringit.userservice.service.item;

import com.yolo.bringit.userservice.dto.item.ItemResponseDto;

import java.util.List;

public interface ItemService {
    //    Item createItem(ItemRequestDto.CreateItem createItemDto);
    List<ItemResponseDto.ItemInfo> getItems(String kind);
}
