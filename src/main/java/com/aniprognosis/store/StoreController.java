package com.aniprognosis.store;

import com.aniprognosis.common.ApiException;import jakarta.validation.Valid;import jakarta.validation.constraints.*;import java.math.BigDecimal;import java.util.List;import org.springframework.http.HttpStatus;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.security.core.Authentication;import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api")
public class StoreController {
    private final PetStoreRepository stores;private final MedicineRepository medicines;
    public StoreController(PetStoreRepository s,MedicineRepository m){stores=s;medicines=m;}
    @GetMapping("/stores") public List<StoreView> stores(){return stores.findAllByApprovedTrueOrderByName().stream().map(this::view).toList();}
    @PostMapping("/stores") @PreAuthorize("hasRole('STORE')") public StoreView register(Authentication a,@Valid @RequestBody StoreRequest r){return view(stores.save(new PetStore(a.getName(),r.name(),r.address(),r.phone())));}
    @GetMapping("/medicines") public List<MedicineView> catalog(){return medicines.findAllByActiveTrueOrderByName().stream().map(this::view).toList();}
    @PostMapping("/medicines") @PreAuthorize("hasRole('STORE')") public MedicineView add(Authentication a,@Valid @RequestBody MedicineRequest r){PetStore s=stores.findByIdAndOwnerEmail(r.storeId(),a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Your store was not found."));if(!s.isApproved())throw new ApiException(HttpStatus.FORBIDDEN,"Store must be approved before publishing products.");return view(medicines.save(new Medicine(s,r.name(),r.description(),r.price(),r.stock())));}
    @PutMapping("/medicines/{id}") @PreAuthorize("hasRole('STORE')") public MedicineView update(Authentication a,@PathVariable String id,@Valid @RequestBody MedicineUpdate r){Medicine m=medicines.findByIdAndStoreOwnerEmail(id,a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Medicine not found."));m.update(r.name(),r.description(),r.price(),r.stock());return view(medicines.save(m));}
    @DeleteMapping("/medicines/{id}") @PreAuthorize("hasRole('STORE')") @org.springframework.web.bind.annotation.ResponseStatus(HttpStatus.NO_CONTENT) public void delete(Authentication a,@PathVariable String id){Medicine m=medicines.findByIdAndStoreOwnerEmail(id,a.getName()).orElseThrow(()->new ApiException(HttpStatus.NOT_FOUND,"Medicine not found."));m.remove();medicines.save(m);}
    private StoreView view(PetStore s){return new StoreView(s.getId(),s.getName(),s.getAddress(),s.getPhone());}private MedicineView view(Medicine m){return new MedicineView(m.getId(),m.getStore().getId(),m.getStore().getName(),m.getName(),m.getDescription(),m.getPrice(),m.getStock());}
    public record StoreRequest(@NotBlank @Size(max=120) String name,@NotBlank @Size(max=300) String address,@Size(max=30) String phone){}
    public record MedicineRequest(@NotBlank String storeId,@NotBlank @Size(max=120) String name,@Size(max=1000) String description,@NotNull @DecimalMin("0.01") BigDecimal price,@Min(0) int stock){}
    public record MedicineUpdate(@NotBlank @Size(max=120) String name,@Size(max=1000) String description,@NotNull @DecimalMin("0.01") BigDecimal price,@Min(0) int stock){}
    public record StoreView(String id,String name,String address,String phone){}public record MedicineView(String id,String storeId,String storeName,String name,String description,BigDecimal price,int stock){}
}
