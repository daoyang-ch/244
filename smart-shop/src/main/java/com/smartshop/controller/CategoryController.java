package com.smartshop.controller;

import com.github.pagehelper.PageInfo;
import com.smartshop.entity.Category;
import com.smartshop.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /** 分类列表页 */
    @GetMapping("/list")
    public String list(Model model) {
        List<Category> list = categoryService.findAllWithCache();
        model.addAttribute("categories", list);
        return "category/list";
    }

    /** 跳转添加页 */
    @GetMapping("/add")
    public String addPage() {
        return "category/add";
    }

    /** 保存/更新 */
    @PostMapping("/save")
    public String save(Category category, RedirectAttributes ra) {
        categoryService.save(category);
        ra.addFlashAttribute("msg", "操作成功");
        return "redirect:/category/list";
    }

    /** 跳转编辑页 */
    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Category category = categoryService.findById(id);
        model.addAttribute("category", category);
        return "category/edit";
    }

    /** 删除 */
    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id, RedirectAttributes ra) {
        categoryService.deleteById(id);
        ra.addFlashAttribute("msg", "删除成功");
        return "redirect:/category/list";
    }
}
