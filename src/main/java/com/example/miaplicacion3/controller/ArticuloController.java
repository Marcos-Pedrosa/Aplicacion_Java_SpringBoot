package com.example.miaplicacion3.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.example.miaplicacion3.entity.Articulo;
import com.example.miaplicacion3.exception.ArticuloNotFoundException;
import com.example.miaplicacion3.service.IArticuloService;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/articulo")
public class ArticuloController {

    private static final String REDIRECT_LISTA = "redirect:/articulo/lista";

    private final IArticuloService articuloService;

    public ArticuloController(IArticuloService articuloService) {
        this.articuloService = articuloService;
    }

    @ModelAttribute("titulo")
    public String titulo() {
        return "Artículos";
    }

    @GetMapping("/lista")
    public String findAll(Model model) {
        model.addAttribute("listaArticulos", articuloService.findAll());
        return "articulo/todos";
    }

    @GetMapping("/id/{id}")
    public String getById(Model model, @PathVariable Long id) {
        model.addAttribute("articulo", buscar(id));
        return "articulo/uno";
    }

    // El borrado es POST (no GET): un enlace o un buscador no debe poder borrar datos
    @PostMapping("/borrar/id/{id}")
    public String deleteById(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        if (!articuloService.deleteById(id)) {
            throw new ArticuloNotFoundException(id);
        }
        redirectAttributes.addFlashAttribute("mensaje", "Artículo eliminado correctamente");
        return REDIRECT_LISTA;
    }

    @GetMapping("/form")
    public String crearArticulo(Model model) {
        model.addAttribute("articulo", new Articulo());
        return "articulo/form";
    }

    @GetMapping("/form/id/{id}")
    public String editarArticulo(Model model, @PathVariable Long id) {
        model.addAttribute("articulo", buscar(id));
        return "articulo/form";
    }

    @PostMapping("/form")
    public String procesarArticulo(@Valid @ModelAttribute("articulo") Articulo articulo,
            BindingResult result, RedirectAttributes redirectAttributes) {

        if (result.hasErrors()) {
            return "articulo/form";
        }

        boolean esNuevo = articulo.getId() == null;
        articuloService.save(articulo);
        redirectAttributes.addFlashAttribute("mensaje",
                esNuevo ? "Artículo creado correctamente" : "Artículo actualizado correctamente");
        return REDIRECT_LISTA;
    }

    private Articulo buscar(Long id) {
        return articuloService.findById(id).orElseThrow(() -> new ArticuloNotFoundException(id));
    }
}
