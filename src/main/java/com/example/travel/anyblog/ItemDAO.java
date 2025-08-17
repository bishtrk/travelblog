package com.example.travel.anyblog;

import com.example.travel.model.Container;
import com.example.travel.model.Item;
import com.example.travel.repository.ItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class ItemDAO {

    private final ItemRepository itemRepository;

    public void findOrCreateItem(String ubId,
                                 Item attr,
                                 Container container) {
        Optional<Item> existing = itemRepository.findByUbId(ubId);
        Item a = new Item();
        if (existing.isEmpty()) {
            a.setCreatedAt(LocalDateTime.now());
            a.setUbId(ubId);
        }
        else
            a = existing.get();

        a.setContainerId(container.getId());
        a.setContainerUbId(container.getUbId());
        a.setTitle(attr.getTitle());
        a.setType(attr.getType());
        a.setProps(attr.getProps());

        a.setUpdatedAt(LocalDateTime.now());
        itemRepository.save(a);

    }
}
