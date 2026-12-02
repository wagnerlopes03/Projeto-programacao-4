package com.br.projeto.controller;

import com.br.projeto.model.UsuarioModel;
import com.br.projeto.service.BonecaService;
import com.br.projeto.service.ColecaoService;
import com.br.projeto.service.ForumService;
import com.br.projeto.service.UsuarioService;
import com.br.projeto.validation.PerfilValidation;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserController {

    private final UsuarioService usuarioService;
    private final ForumService forumService;
    private final BonecaService bonecaService;
    private final ColecaoService colecaoService;
    private static boolean colecaoPublica = true;

    public UserController(UsuarioService usuarioService, ForumService forumService,
                          BonecaService bonecaService, ColecaoService colecaoService) {
        this.usuarioService = usuarioService;
        this.forumService = forumService;
        this.bonecaService = bonecaService;
        this.colecaoService = colecaoService;
    }

    @GetMapping("/colecao")
    public String paginaColecao(HttpSession session, Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("itens", colecaoService.listarPorUsuario(usuarioLogado.getId()));
        model.addAttribute("bonecas", bonecaService.listarTodas());
        model.addAttribute("colecaoPublica", colecaoPublica);
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "user/colecao";
    }

    @PostMapping("/colecao/adicionar")
    public String adicionarBoneca(@RequestParam(value = "bonecaId", required = false) Integer bonecaId,
                                  HttpSession session, RedirectAttributes redirectAttributes) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        try {
            colecaoService.adicionar(usuarioLogado.getId(), bonecaId);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("erro", e.getMessage());
        }
        return "redirect:/user/colecao";
    }

    @GetMapping("/perfil")
    public String paginaPerfil(HttpSession session, Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        UsuarioModel usuario = usuarioService.buscarPorId(usuarioLogado.getId()).orElse(null);
        if (usuario == null) {
            session.invalidate();
            return "redirect:/auth/login";
        }

        model.addAttribute("usuario", usuario);
        model.addAttribute("bonecas", bonecaService.listarTodas());
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "user/perfil";
    }

    @GetMapping("/posts")
    public String paginaPosts(HttpSession session, Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        model.addAttribute("posts", forumService.listarPorUsuario(usuarioLogado.getId()));
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "user/meus-posts";
    }

    @PostMapping("/perfil/atualizar")
    public String atualizarPerfil(@Validated(PerfilValidation.class) @ModelAttribute("usuario") UsuarioModel usuario,
                                  BindingResult result, HttpSession session, Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        // "usuario" aqui é só o formulário (descartável): nunca é salvo diretamente.
        UsuarioModel atualizado = usuarioService.atualizarPerfil(usuarioLogado.getId(), usuario, result);
        if (result.hasErrors()) {
            model.addAttribute("bonecas", bonecaService.listarTodas());
            model.addAttribute("usuarioLogado", usuarioLogado);
            return "user/perfil";
        }

        session.setAttribute("usuarioLogado", atualizado);
        return "redirect:/user/perfil";
    }

    @PostMapping("/perfil/excluir")
    public String excluirConta(HttpSession session) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        usuarioService.excluirUsuario(usuarioLogado.getId());
        session.invalidate();
        return "redirect:/";
    }
}