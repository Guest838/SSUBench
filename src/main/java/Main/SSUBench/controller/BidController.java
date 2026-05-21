package Main.SSUBench.controller;

import Main.SSUBench.dto.BidDTO;
import Main.SSUBench.dto.PageResponse;
import Main.SSUBench.security.jwt.JwtContextDetails;
import Main.SSUBench.service.BidService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;


    @Validated
    @RestController
    @RequestMapping("/api/v1/bids")
    @SecurityRequirement(name = "bearer-jwt")
    public class BidController {
        private final BidService bidService;

        public BidController(BidService bidService) {
            this.bidService = bidService;
        }
        @GetMapping("/me")
        public ResponseEntity<PageResponse<BidDTO>> getMyBids(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable,@AuthenticationPrincipal JwtContextDetails user) {

            Page<BidDTO> result = bidService.findByUserId(pageable, user);
            if (result != null) {
                return ResponseEntity.ok(PageResponse.from(result));
            } else {
                return ResponseEntity.notFound().build();
            }
        }
        @GetMapping("/")
        @PreAuthorize("hasRole('ADMIN')")
        public ResponseEntity<PageResponse<BidDTO>> getBids(@PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
            Page<BidDTO> result = bidService.findAll(pageable);
            if (result != null) {
                return ResponseEntity.ok(PageResponse.from(result));
            } else {
                return ResponseEntity.notFound().build();
            }
        }

        @GetMapping("/{id}")
        @PreAuthorize("@bidAccessService.canFind(#id, authentication)")
        public ResponseEntity<BidDTO> getBidByID(@PathVariable Long id) {
            BidDTO result = bidService.findById(id);
            if (result != null) {
                return ResponseEntity.ok(result);
            }
            else {
                return ResponseEntity.notFound().build();
            }
        }
        @PostMapping("/")
        @PreAuthorize("hasRole('EXECUTOR')or hasRole('ADMIN')")
        public ResponseEntity<BidDTO> create(@Valid @RequestBody BidDTO bidDTO) {
            return ResponseEntity.ok(bidService.create(bidDTO));
        }


        @PreAuthorize("@bidAccessService.canUpdateAccepted(#id, authentication)")
        @PostMapping ("/accept/{id}") ResponseEntity<BidDTO> updateAccept(@PathVariable Long id, Boolean accepted) {

            return  ResponseEntity.ok(bidService.updateAccept(id, accepted));

        }



        @PreAuthorize("hasRole('ADMIN')")
        @DeleteMapping ("/{id}") ResponseEntity<String> delete(@RequestParam @NotNull Long id) {
            bidService.deleteById(id);
            return ResponseEntity.noContent().build();
        }

    }


