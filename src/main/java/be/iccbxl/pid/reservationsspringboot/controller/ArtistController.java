package be.iccbxl.pid.reservationsspringboot.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import be.iccbxl.pid.reservationsspringboot.model.Artist;
import be.iccbxl.pid.reservationsspringboot.service.ArtistService;

@Controller
public class ArtistController {

    private final ArtistService artistService;

    public ArtistController(ArtistService artistService) {
        this.artistService = artistService;
    }

    @GetMapping("/artists")
    public String index(Model model) {
        List<Artist> artists = artistService.getAllArtists();

        model.addAttribute("artists", artists);
        model.addAttribute("title", "Liste des artistes");

        return "artist/index";
    }

    @GetMapping("/artists/{id}")
    public String show(Model model, @PathVariable("id") long id) {

        Artist artist = artistService.getArtist(id);

        model.addAttribute("artist", artist);
        model.addAttribute("title", "Fiche d'un artiste");

        return "artist/show";
    }

    @GetMapping("/artists/{id}/edit")
    public String edit(Model model, @PathVariable long id,
                       HttpServletRequest request) {

        Artist artist = artistService.getArtist(id);

        if (artist == null) {
            return "redirect:/artists";
        }

        model.addAttribute("artist", artist);

        // Récupérer la page précédente
        String referrer = request.getHeader("Referer");

        if (referrer != null && !referrer.isBlank()) {
            model.addAttribute("back", referrer);
        } else {
            model.addAttribute("back", "/artists/" + artist.getId());
        }

        return "artist/edit";
    }

    @PutMapping("/artists/{id}/edit")
    public String update(
            @Valid @ModelAttribute("artist") Artist artist,
            BindingResult bindingResult,
            @PathVariable long id,
            Model model) {

        Artist existing = artistService.getArtist(id);

        if (existing == null) {
            return "redirect:/artists";
        }

        artist.setId(id);

        if (bindingResult.hasErrors()) {
            model.addAttribute("back", "/artists/" + id);
            return "artist/edit";
        }

        artistService.updateArtist(id, artist);

        return "redirect:/artists/" + id;
    }

    @GetMapping("/artists/create")
    public String create(Model model) {

        Artist artist = new Artist();

        model.addAttribute("artist", artist);
        model.addAttribute("back", "/artists");

        return "artist/create";
    }

    @PostMapping("/artists/create")
    public String store(
            @Valid @ModelAttribute("artist") Artist artist,
            BindingResult bindingResult,
            Model model) {

        if (bindingResult.hasErrors()) {
            model.addAttribute("back", "/artists");
            return "artist/create";
        }

        artistService.addArtist(artist);

        return "redirect:/artists/" + artist.getId();
    }
}