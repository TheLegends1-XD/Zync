package com.example.ProyectoZYNC.service;

import com.example.ProyectoZYNC.model.Juego;
import org.springframework.stereotype.Service;
import java.util.Arrays;
import java.util.List;

@Service
public class JuegoService {

    public List<Juego> obtenerJuegos() {
        return Arrays.asList(
                new Juego("Zelda", "https://images.igdb.com/igdb/image/upload/t_cover_big/co3p2d.jpg", "1500"),
                new Juego("Minecraft", "https://images.igdb.com/igdb/image/upload/t_cover_big/co49p5.jpg", "2200"),
                new Juego("Valorant", "https://images.igdb.com/igdb/image/upload/t_cover_big/co2mvt.jpg", "3100"),
                new Juego("League of Legends", "https://images.igdb.com/igdb/image/upload/t_cover_big/co49p6.jpg", "245K"),
                new Juego("Fortnite", "https://images.igdb.com/igdb/image/upload/t_cover_big/co2ekt.jpg", "1800"),
                new Juego("CS:GO 2", "https://images.igdb.com/igdb/image/upload/t_cover_big/co6s0a.jpg", "2500"),
                new Juego("Apex Legends", "https://images.igdb.com/igdb/image/upload/t_cover_big/co1nxb.jpg", "1900")
        );
    }
}
