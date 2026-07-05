package com.smartshop.controller;

import com.github.pagehelper.PageInfo;
import com.smartshop.entity.Category;
import com.smartshop.entity.Product;
import com.smartshop.service.CategoryService;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    /**
     * 商品列表（支持多条件搜索 + 分页）
     */
    @GetMapping("/list")
    public String list(@RequestParam(required = false) Integer catId,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) Double minPrice,
                       @RequestParam(required = false) Double maxPrice,
                       @RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "5") int pageSize,
                       Model model) {

        PageInfo<Product> pageInfo;
        if (catId != null || (keyword != null && !keyword.isEmpty()) ||
                minPrice != null || maxPrice != null) {
            // 有查询条件 → 动态搜索
            pageInfo = productService.search(catId, keyword, minPrice, maxPrice, pageNum, pageSize);
        } else {
            // 无查询条件 → 全量分页
            pageInfo = productService.findAll(pageNum, pageSize);
        }

        List<Category> categories = categoryService.findAllWithCache();

        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("categories", categories);
        // 回显搜索条件
        model.addAttribute("catId", catId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "product/list";
    }

    /** 商品详情 */
    @GetMapping("/detail/{id}")
    public String detail(@PathVariable Integer id, Model model) {
        Product product = productService.findByIdWithCache(id);
        model.addAttribute("product", product);
        return "product/detail";
    }

    /** 跳转添加页 */
    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        model.addAttribute("product", new Product());
        return "product/add";
    }

    /** 保存商品 */
    @PostMapping("/save")
    public String save(Product product,
                       @RequestParam("releaseDateStr")
                       @DateTimeFormat(pattern = "yyyy-MM-dd") Date releaseDate,
                       RedirectAttributes ra) {
        product.setReleaseDate(releaseDate);
        productService.save(product);
        ra.addFlashAttribute("msg", "添加成功");
        return "redirect:/product/list";
    }

    /** 跳转编辑页 */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Product product = productService.findById(id);
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        return "product/edit";
    }

    /** 更新商品 */
    @PostMapping("/update")
    public String update(Product product,
                         @RequestParam("releaseDateStr")
                         @DateTimeFormat(pattern = "yyyy-MM-dd") Date releaseDate,
                         RedirectAttributes ra) {
        product.setReleaseDate(releaseDate);
        productService.update(product);
        ra.addFlashAttribute("msg", "更新成功");
        return "redirect:/product/list";
    }

    /** 删除商品 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        productService.deleteById(id);
        ra.addFlashAttribute("msg", "删除成功");
        return "redirect:/product/list";
    }
}
