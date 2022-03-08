package net.orbitgames.brawl.map;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.lang.ref.SoftReference;
import java.net.URL;

import javax.imageio.ImageIO;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;

public class MapRenderertest extends MapRenderer {
    @Override
    public void render(MapView mapView, MapCanvas mapCanvas, Player player) {
        BufferedImage img;
        try {

            img = ImageIO.read(new File(Bukkit.getWorldContainer(),"test.jpg"));
        } catch (IOException e) {
            e.printStackTrace();
            return;
        }
        mapView.setScale(MapView.Scale.NORMAL);
        mapCanvas.drawImage(5,5,img);
    }

}
