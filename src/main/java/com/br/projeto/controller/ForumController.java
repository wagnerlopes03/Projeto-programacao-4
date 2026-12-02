package com.br.projeto.controller;

import com.br.projeto.model.ComentarioModel;
import com.br.projeto.model.PostModel;
import com.br.projeto.model.UsuarioModel;
import com.br.projeto.service.CategoriaService;
import com.br.projeto.service.ForumService;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/forum")
public class ForumController {

    private final ForumService forumService;
    private final CategoriaService categoriaService;

    public ForumController(ForumService forumService, CategoriaService categoriaService) {
        this.forumService = forumService;
        this.categoriaService = categoriaService;
    }

    @GetMapping
    public String paginaForum(HttpSession session, Model model) {
        model.addAttribute("posts", forumService.listarTodos());
        model.addAttribute("usuarioLogado", session.getAttribute("usuarioLogado"));
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("post", new PostModel());
        return "forum/forum";
    }

    @PostMapping("/novo-topico/salvar")
    public String salvarTopico(@Valid @ModelAttribute("post") PostModel post,
                               BindingResult result,
                               HttpSession session,
                               Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        if (!result.hasErrors()) {
            post.setUsuario(usuarioLogado);
            if (forumService.salvarTopico(post)) {
                return "redirect:/forum";
            }
            result.rejectValue("topico", "regra.duplicado",
                    "Você já criou um tópico com esse título nessa categoria");
        }

        model.addAttribute("posts", forumService.listarTodos());
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("categorias", categoriaService.listarTodas());
        model.addAttribute("abrirForm", true);
        return "forum/forum";
    }

    @GetMapping("/discussao/{id}")
    public String paginaDiscussao(@PathVariable Integer id, HttpSession session, Model model) {
        Optional<PostModel> post = forumService.buscarPorId(id);
        if (post.isEmpty()) {
            return "redirect:/forum";
        }

        model.addAttribute("post", post.get());
        model.addAttribute("comentarios", forumService.listarComentarios(id));
        model.addAttribute("comentario", new ComentarioModel());
        model.addAttribute("usuarioLogado", session.getAttribute("usuarioLogado"));
        return "forum/discussao";
    }

    @PostMapping("/discussao/{postId}/responder")
    public String responderTopico(@PathVariable Integer postId,
                                  @Valid @ModelAttribute("comentario") ComentarioModel comentario,
                                  BindingResult result,
                                  HttpSession session,
                                  Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        Optional<PostModel> post = forumService.buscarPorId(postId);
        if (post.isEmpty()) {
            return "redirect:/forum";
        }

        if (!result.hasErrors()) {
            forumService.responder(postId, comentario, usuarioLogado);
            return "redirect:/forum/discussao/" + postId;
        }

        model.addAttribute("post", post.get());
        model.addAttribute("comentarios", forumService.listarComentarios(postId));
        model.addAttribute("usuarioLogado", usuarioLogado);
        return "forum/discussao";
    }

    @GetMapping("/discussao/{id}/editar")
    public String formEditarTopico(@PathVariable Integer id, HttpSession session, Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        Optional<PostModel> post = forumService.buscarPorId(id);
        if (post.isEmpty()) {
            return "redirect:/forum";
        }
        if (!forumService.ehAutor(post.get(), usuarioLogado)) {
            return "redirect:/forum/discussao/" + id;
        }

        model.addAttribute("post", post.get());
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "forum/editar-topico";
    }

    @PostMapping("/discussao/{id}/editar")
    public String editarTopico(@PathVariable Integer id,
                               @Valid @ModelAttribute("post") PostModel post,
                               BindingResult result,
                               HttpSession session,
                               Model model) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        Optional<PostModel> existente = forumService.buscarPorId(id);
        if (existente.isEmpty()) {
            return "redirect:/forum";
        }
        if (!forumService.ehAutor(existente.get(), usuarioLogado)) {
            return "redirect:/forum/discussao/" + id;
        }

        if (!result.hasErrors()) {
            ForumService.Resultado resultado = forumService.editarTopico(id, post, usuarioLogado);
            switch (resultado) {
                case SUCESSO, NAO_AUTORIZADO:
                    return "redirect:/forum/discussao/" + id;
                case NAO_ENCONTRADO:
                    return "redirect:/forum";
                case DUPLICADO:
                    result.rejectValue("topico", "regra.duplicado",
                            "Você já criou um tópico com esse título nessa categoria");
                    break;
            }
        }

        post.setId(id);
        model.addAttribute("usuarioLogado", usuarioLogado);
        model.addAttribute("categorias", categoriaService.listarTodas());
        return "forum/editar-topico";
    }

    @PostMapping("/discussao/{id}/excluir")
    public String excluirTopico(@PathVariable Integer id, HttpSession session) {
        UsuarioModel usuarioLogado = (UsuarioModel) session.getAttribute("usuarioLogado");
        if (usuarioLogado == null) {
            return "redirect:/auth/login";
        }

        ForumService.Resultado resultado = forumService.excluirTopico(id, usuarioLogado);
        if (resultado == ForumService.Resultado.NAO_AUTORIZADO) {
            return "redirect:/forum/discussao/" + id;
        }
        return "redirect:/forum";
    }
}
