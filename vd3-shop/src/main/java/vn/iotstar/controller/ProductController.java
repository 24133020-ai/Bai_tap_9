package vn.iotstar.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import vn.iotstar.dto.ProductDTO;
import vn.iotstar.security.CustomUserDetails;
import vn.iotstar.service.ProductService;

import java.util.Objects;

@Controller
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {
    private final ProductService productService;

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String keyword,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       Model model) {
        model.addAttribute("products", productService.findAll(keyword, page, size));
        model.addAttribute("keyword", keyword);
        model.addAttribute("size", size);
        return "products/list";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("productDTO", new ProductDTO());
        model.addAttribute("mode", "create");
        return "products/form";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("productDTO") ProductDTO dto,
                         BindingResult result,
                         @RequestParam(required = false) MultipartFile image,
                         Authentication authentication,
                         Model model,
                         RedirectAttributes redirect) {
        if (result.hasErrors()) {
            model.addAttribute("mode", "create");
            return "products/form";
        }
        CustomUserDetails me = (CustomUserDetails) authentication.getPrincipal();
        dto.setUserId(me.getId());
        try {
            productService.create(dto, image);
            redirect.addFlashAttribute("success", "Tạo sản phẩm thành công.");
            return "redirect:/products";
        } catch (IllegalArgumentException | IllegalStateException e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("mode", "create");
            return "products/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable Long id, Authentication authentication,
                       Model model, RedirectAttributes redirect) {
        try {
            ProductDTO dto = productService.findById(id);
            assertCanModify(dto, authentication);
            model.addAttribute("productDTO", dto);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/products";
        }
        model.addAttribute("mode", "edit");
        return "products/form";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Long id,
                       @Valid @ModelAttribute("productDTO") ProductDTO dto,
                       BindingResult result,
                       @RequestParam(required = false) MultipartFile image,
                       Authentication authentication,
                       Model model,
                       RedirectAttributes redirect) {
        ProductDTO current;
        try {
            current = productService.findById(id);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/products";
        }
        assertCanModify(current, authentication);

        dto.setId(id);
        dto.setImageUrl(current.getImageUrl()); // giữ preview ảnh khi form báo lỗi
        if (result.hasErrors()) {
            model.addAttribute("mode", "edit");
            return "products/form";
        }
        try {
            productService.update(id, dto, image);
            redirect.addFlashAttribute("success", "Cập nhật sản phẩm thành công.");
            return "redirect:/products";
        } catch (IllegalArgumentException | IllegalStateException e) {
            result.reject("product.error", e.getMessage());
            model.addAttribute("mode", "edit");
            return "products/form";
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, Authentication authentication, RedirectAttributes redirect) {
        try {
            assertCanModify(productService.findById(id), authentication);
            productService.delete(id);
            redirect.addFlashAttribute("success", "Xóa sản phẩm thành công.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/products";
    }

    /** Chỉ chủ sở hữu hoặc ADMIN mới được sửa/xóa (hướng dẫn gốc không kiểm tra điều này). */
    private void assertCanModify(ProductDTO product, Authentication authentication) {
        CustomUserDetails me = (CustomUserDetails) authentication.getPrincipal();
        if (!me.isAdmin() && !Objects.equals(product.getUserId(), me.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền với sản phẩm này");
    }
}
