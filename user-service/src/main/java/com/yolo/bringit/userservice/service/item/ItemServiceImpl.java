package com.yolo.bringit.userservice.service.item;

import com.yolo.bringit.userservice.dto.item.ItemResponseDto;
import com.yolo.bringit.userservice.repository.item.ItemCategoryRepository;
import com.yolo.bringit.userservice.repository.item.ItemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final ItemCategoryRepository itemCategoryRepository;

//    @Override
//    @Transactional
//    public Item createItem(ItemRequestDto.CreateItem createItemDto) {
//        // 카테고리 코드로 카테고리가 있는지 확인
//        Optional<ItemCategory> optionalItemCategory = itemCategoryRepository.findByCategoryCode(createItemDto.getCategoryCode());
//
//        // 아이템 이름으로 해당 아이템이 있는지 확인
//        Optional<Item> optionalItem = itemRepository.findByName(createItemDto.getItemName());
//
//        if (optionalItem.isEmpty() && !optionalItemCategory.isEmpty()) { // 아이템은 없고 아이템 카테고리는 있으면
//
//            // 아이템 생성
//            Item createdItem = itemRepository.save(Item.builder()
//                            .name(createItemDto.getItemName())
//                            .cost(createItemDto.getItemCost())
//                            .itemCategory(optionalItemCategory.get())
//                            .build());
//
//            return createdItem;
//
//        } else { // 이메일이 있으면
//            return optionalItem.get();
//        }
//    }

    @Override
    public List<ItemResponseDto.ItemInfo> getItems(String kind) {
        String itemcategory;
        switch (kind.toLowerCase()) {
            case "title":
                itemcategory = "TIT";
                break;
            case "character":
                itemcategory = "CHA";
                break;
            case "badge":
                itemcategory = "BAD";
                break;
            default:
                throw new IllegalArgumentException("유효하지 않은 아이템입니다: ");
        }

        return itemRepository.findByItemCategoryCode(itemcategory)
                .stream()
                .map(item -> ItemResponseDto.ItemInfo.builder()
                        .itemUid(item.getItemUid())
                        .name(item.getName())
                        .cost(item.getCost())
                        .categoryCode(item.getItemCategory().getCategoryCode())
                        .categoryName(item.getItemCategory().getName())
                        .img1(
                                item.getItemFiles().stream()
                                        .map(f -> f.getYoloFile())
                                        .filter(Objects::nonNull)
                                        .filter(yf -> !yf.getExt().equals("glb"))
                                        .map(yf -> yf.getPath())
                                        .filter(Objects::nonNull)
                                        .findFirst()
                                        .orElse(null)
                        )
                        .img2(
                                item.getItemFiles().stream()
                                        .map(f -> f.getYoloFile())
                                        .filter(Objects::nonNull)
                                        .filter(yf -> yf.getExt().equals("glb"))
                                        .map(yf -> yf.getPath())
                                        .filter(Objects::nonNull)
                                        .findFirst()
                                        .orElse(null)
                        )
                        .build()
                )
                .collect(Collectors.toList());
    }
}
