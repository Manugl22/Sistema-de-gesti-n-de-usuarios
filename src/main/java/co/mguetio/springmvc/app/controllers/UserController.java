package co.mguetio.springmvc.app.controllers;

import co.mguetio.springmvc.app.models.UserEntity;
import co.mguetio.springmvc.app.services.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/users")
@SessionAttributes({"user"})
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping({"/view"})
    public String view(Model model){
        model.addAttribute("title", "Hola mundo");
        model.addAttribute("message", "Esta una aplicacion de ejemplo.");
        model.addAttribute("user", new UserEntity("Manuel", "Guetio"));
        return "view";//nombre de la plantilla html
    }

    @GetMapping
    public String listAll (Model model){
        model.addAttribute("title", "Listado de usuarios");
        model.addAttribute("users", userService.findAll());
        return "list";
    }

    @GetMapping("/form")
    public String form(Model model){
        model.addAttribute("title", "Crear Usuario");
        model.addAttribute("user", new UserEntity());
        return "form";
    }

    @GetMapping("/form/{id}")
    public String form(@PathVariable Long id, Model model, RedirectAttributes redirect){

        Optional<UserEntity> userEntityOptional = userService.findById(id);
        if (userEntityOptional.isPresent()){
            model.addAttribute("title", "Editar Usuario");
            model.addAttribute("user", userEntityOptional.get());
            return "form";
        }
        redirect.addFlashAttribute("error", "El usuario con el id " +
                id + " no existe en el sistema.");
        return "redirect:/users";
    }

    @PostMapping
    public String form(@Valid @ModelAttribute("user") UserEntity userEntity, BindingResult result, Model model, RedirectAttributes redirect, SessionStatus status){

        if (result.hasErrors()){
            result.getAllErrors().forEach(e -> System.out.println("ERROR -> " + e.getDefaultMessage()));
            model.addAttribute("title", "Validando Formulario");
            return "form";
        }
        String message = userEntity.getId() != null && userEntity.getId() > 0 ? "El usuario " + userEntity.getName()
                + " se ha actualizado con exito." : "El usuario " + userEntity.getName()
                + " se ha creado con exito.";

        userService.save(userEntity);
        status.setComplete();
        redirect.addFlashAttribute("success", message);
        return "redirect:/users";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirect){
        Optional<UserEntity> userEntityOptional = userService.findById(id);
        if (userEntityOptional.isPresent()) {
            redirect.addFlashAttribute("success", "El usuario " + userEntityOptional.get().getName()
            + " se ha eliminado con exito.");
            userService.deleteById(id);
            return "redirect:/users";
        }
        redirect.addFlashAttribute("error", "El usuario con el id " +
                id + " no existe en el sistema.");
        return "redirect:/users";
    }
}
