package org.msominj.mycaller.blocking;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/blocks")
public class BlocklistController {

    private final BlocklistService blocklistService;

    public BlocklistController(BlocklistService blocklistService) {
        this.blocklistService = blocklistService;
    }

    @PostMapping
    BlockNumberResponse block(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody BlockNumberRequest request) {
        return blocklistService.block(userId, request);
    }
}
