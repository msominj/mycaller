package org.msominj.mycaller.blocking;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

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
            @Valid @RequestBody(required = false) BlockNumberRequestWithReason request,
            @RequestParam(required = false) String phoneNumber,
            @RequestParam(required = false) String reason) {
        BlockNumberRequest req = request != null ? request : new SimpleBlockNumberRequest(phoneNumber);
        if (reason != null && !reason.isEmpty()) {
            req = new BlockNumberRequestWithReason(req.phoneNumber(), reason);
        }
        return blocklistService.block(userId, req);
    }

    @PostMapping("/bulk")
    BulkBlockNumberResponse blockBulk(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @Valid @RequestBody BulkBlockNumberRequest request) {
        return blocklistService.blockBulk(userId, request);
    }

    @DeleteMapping
    BlockNumberResponse unblock(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId,
            @RequestParam String phoneNumber,
            @RequestParam(required = false) String reason) {
        return blocklistService.unblock(userId, phoneNumber, reason);
    }

    @GetMapping
    List<BlockNumberResponse> list(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId) {
        return blocklistService.findBlocked(userId);
    }

    @GetMapping("/audit")
    List<BlockUnblockAuditDTO> audit(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-user") String userId) {
        return blocklistService.getAuditHistory(userId);
    }
}
