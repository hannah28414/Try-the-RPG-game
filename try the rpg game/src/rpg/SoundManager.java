package rpg;

import javax.sound.sampled.*;
import java.io.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundManager {

    // Hena bn3ml Thread gded 3shan el soot yshtghl fih b3id 3n el lo3ba 3shan may3mlsh Lag
    private static final ExecutorService soundCore = Executors.newCachedThreadPool();

    // Dol makhzn (Cache) bnshel fihom el sot 3shan man7mlhash mn el hard kol shwaya
    private static final Map<String, byte[]> audioDataCache = new HashMap<>();
    private static final Map<String, AudioFormat> audioFormatCache = new HashMap<>();

    // El function di btload kol el aswat awl ma tft7 el le3ba
    public static void loadAllSounds() {
        soundCore.submit(() -> {
            // Asamy el files ely 3ndak fel folder
            String[] files = {
                    "start.wav.wav",
                    "shield.wav",
                    "mage.wav",
                    "archer.wav",
                    "archcerspecial.wav",
                    "warrior.wav"
            };
            // Bnmshy 3lihom wahed wahed w n3mlhom load
            for (String file : files) cacheSound(file);
        });
    }

    // Di bt2ra el file mn el hard w t7oto fel Ram (Cache)
    private static void cacheSound(String filename) {
        try {
            InputStream is = null;
            // Bndawar 3la el file f kza mkan 3shan law msh mawgood hna yla2ih hnak
            File f = new File("src/image/" + filename);
            if (!f.exists()) f = new File("try the rpg game/src/image/" + filename);

            if (f.exists()) {
                is = new FileInputStream(f);
            } else {
                // Law msh mawgood ka file 3adi, bndawar gwa el Jar (resources)
                URL url = SoundManager.class.getResource("/image/" + filename);
                if (url != null) is = url.openStream();
            }

            if (is != null) {
                // Bn2ra el data
                InputStream bufferedIn = new BufferedInputStream(is);
                AudioInputStream sourceStream = AudioSystem.getAudioInputStream(bufferedIn);
                AudioFormat sourceFormat = sourceStream.getFormat();

                // FIX MOHM GEDAN
                // Hena bnshoof law el soot 32-bit (aly awy) Java mbtshghlosh
                // Fa bn7wlo l 16-bit 3shan my3mlsh Crash
                AudioFormat decodedFormat = sourceFormat;
                AudioInputStream decodedStream = sourceStream;

                if (sourceFormat.getEncoding() != AudioFormat.Encoding.PCM_SIGNED || sourceFormat.getSampleSizeInBits() > 16) {
                    // Code el ta7weel
                    AudioFormat targetFormat = new AudioFormat(
                            AudioFormat.Encoding.PCM_SIGNED,
                            sourceFormat.getSampleRate(),
                            16, // Khaleeh 16-bit
                            sourceFormat.getChannels(),
                            sourceFormat.getChannels() * 2,
                            sourceFormat.getSampleRate(),
                            false
                    );
                    decodedStream = AudioSystem.getAudioInputStream(targetFormat, sourceStream);
                    decodedFormat = targetFormat;
                }

                // Bnkhzn el data b2a
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buffer = new byte[4096];
                int read;
                while ((read = decodedStream.read(buffer)) != -1) {
                    out.write(buffer, 0, read);
                }

                synchronized (audioDataCache) {
                    audioDataCache.put(filename, out.toByteArray());
                    audioFormatCache.put(filename, decodedFormat);
                }
                sourceStream.close();
                decodedStream.close();
            }
        } catch (Exception e) { /* Law fih error e3ml ignore 3shan el le3ba mto2fsh */ }
    }

    // Di el function ely btnadeh 3leha lma t3oz tshghl soot
    public static void play(String filename) {
        soundCore.submit(() -> {
            try {
                // Bngeeb el data mn el Cache
                byte[] data;
                AudioFormat format;
                synchronized (audioDataCache) {
                    data = audioDataCache.get(filename);
                    format = audioFormatCache.get(filename);
                }

                // Law el soot msh mawgood, mat3mlsh haga
                if (data == null) return;

                // Bnshghl el soot b2a
                ByteArrayInputStream bais = new ByteArrayInputStream(data);
                AudioInputStream audioStream = new AudioInputStream(bais, format, data.length / format.getFrameSize());
                DataLine.Info info = new DataLine.Info(Clip.class, format);
                Clip clip = (Clip) AudioSystem.getLine(info);
                clip.open(audioStream);
                clip.start();
                // Awl ma el soot ykhalas, bn2fel el clip 3shan el memory
                clip.addLineListener(e -> { if (e.getType() == LineEvent.Type.STOP) clip.close(); });
            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }
}