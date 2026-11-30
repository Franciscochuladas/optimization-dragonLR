package com.dragonlr.bt3;

import android.app.Activity;
import android.app.AlertDialog;
import android.net.Uri;
import android.text.InputType;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.io.RandomAccessFile;

/** Installs one native PS2 BT3 PAK as an existing character-model file replacement. */
final class ModelReplacementInstaller {
    private static final long MODEL_BUFFER_CAPACITY = 0xCE000L;
    private static final int CHARACTER_MODEL_BASE = 0x590;

    private ModelReplacementInstaller() { }

    static void prompt(Activity activity, Uri uri, File modsDirectory, Runnable refresh) {
        LinearLayout form = new LinearLayout(activity);
        form.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (activity.getResources().getDisplayMetrics().density * 18.0f);
        form.setPadding(padding, padding / 2, padding, 0);

        TextView help = new TextView(activity);
        help.setText("ID del personaje: 0–160 (decimal). Traje: 0–3. El modelo alternativo usa el grupo +4 del juego.");
        form.addView(help);

        EditText character = new EditText(activity);
        character.setSingleLine(true);
        character.setInputType(InputType.TYPE_CLASS_NUMBER);
        character.setHint("ID del personaje (0–160)");
        form.addView(character);

        EditText costume = new EditText(activity);
        costume.setSingleLine(true);
        costume.setInputType(InputType.TYPE_CLASS_NUMBER);
        costume.setHint("Traje (0–3)");
        form.addView(costume);

        CheckBox alternate = new CheckBox(activity);
        alternate.setText("Variante alternativa (+4)");
        form.addView(alternate);

        new AlertDialog.Builder(activity)
                .setTitle("Asignar modelo al personaje")
                .setView(form)
                .setNegativeButton("CANCELAR", null)
                .setPositiveButton("CONTINUAR", (dialog, which) -> {
                    final int characterId;
                    final int costumeId;
                    try {
                        characterId = Integer.parseInt(character.getText().toString().trim());
                        costumeId = Integer.parseInt(costume.getText().toString().trim());
                    } catch (NumberFormatException error) {
                        Toast.makeText(activity, "Introduce un ID y un traje válidos.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (characterId < 0 || characterId > 0xA0 || costumeId < 0 || costumeId > 3) {
                        Toast.makeText(activity, "El ID debe estar entre 0 y 160 y el traje entre 0 y 3.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    int fileId = CHARACTER_MODEL_BASE + characterId * 10 + costumeId + (alternate.isChecked() ? 4 : 0);
                    File target = new File(new File(modsDirectory, "pzs3us1"),
                            String.format(java.util.Locale.ROOT, "%05d.bin", fileId));
                    Runnable install = () -> copyAndInstall(activity, uri, target, fileId, refresh);
                    if (target.exists()) {
                        new AlertDialog.Builder(activity)
                                .setTitle("Reemplazar modelo instalado")
                                .setMessage("Ya existe un reemplazo para este personaje y traje. ¿Quieres sustituirlo?")
                                .setNegativeButton("CANCELAR", null)
                                .setPositiveButton("REEMPLAZAR", (confirm, selected) -> install.run())
                                .show();
                    } else {
                        install.run();
                    }
                })
                .show();
    }

    private static void copyAndInstall(Activity activity, Uri uri, File target, int fileId, Runnable refresh) {
        Toast.makeText(activity, "Validando e instalando modelo...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            File temporary = null;
            File backup = null;
            String failure = null;
            try {
                File parent = target.getParentFile();
                if (parent == null || (!parent.isDirectory() && !parent.mkdirs())) {
                    throw new IOException("No se pudo preparar la carpeta de reemplazos.");
                }
                temporary = new File(parent, target.getName() + ".tmp-" + System.nanoTime());
                long total = 0L;
                try (InputStream input = activity.getContentResolver().openInputStream(uri);
                     FileOutputStream output = new FileOutputStream(temporary)) {
                    if (input == null) throw new IOException("No se pudo abrir el archivo seleccionado.");
                    byte[] buffer = new byte[32768];
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        total += count;
                        long transferSize = ((total + 2047L) / 2048L) * 2048L;
                        if (total > MODEL_BUFFER_CAPACITY || transferSize > MODEL_BUFFER_CAPACITY) {
                            throw new IOException("El modelo supera la capacidad del búfer del motor (0xCE000 bytes).");
                        }
                        output.write(buffer, 0, count);
                    }
                    output.getFD().sync();
                }
                validatePs2Pak(temporary);

                if (target.exists()) {
                    backup = new File(parent, target.getName() + ".backup-" + System.nanoTime());
                    if (!target.renameTo(backup)) throw new IOException("No se pudo respaldar el reemplazo anterior.");
                }
                if (!temporary.renameTo(target)) {
                    if (backup != null) backup.renameTo(target);
                    throw new IOException("No se pudo colocar el modelo en la ruta AFS.");
                }
                if (backup != null) backup.delete();
            } catch (Exception error) {
                failure = error.getMessage() == null ? "Error al instalar el modelo." : error.getMessage();
            } finally {
                if (temporary != null && temporary.exists()) temporary.delete();
            }

            final String errorText = failure;
            activity.runOnUiThread(() -> {
                if (errorText == null) {
                    Toast.makeText(activity, "Modelo instalado en PZS3US1.AFS, entrada " + fileId + ".", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(activity, "No se pudo instalar el modelo: " + errorText, Toast.LENGTH_LONG).show();
                }
                if (refresh != null) refresh.run();
            });
        }, "DragonLR-Model-Replacement").start();
    }

    /*
     * PS2 BT3 PAK outer layout: LE entry count at byte 0, followed by
     * count+1 LE offsets at byte 4. The final offset must equal file length.
     * Payloads are deliberately left opaque; this checks the container only.
     */
    private static void validatePs2Pak(File file) throws IOException {
        if (!file.isFile() || file.length() < 8L) {
            throw new IOException("El archivo está vacío o no contiene una tabla PAK completa.");
        }
        try (RandomAccessFile input = new RandomAccessFile(file, "r")) {
            long entryCount = readLittleEndianU32(input, 0L);
            long tableEnd = 4L + (entryCount + 1L) * 4L;
            if (entryCount == 0L || entryCount > 65536L || tableEnd > file.length()) {
                throw new IOException("La cantidad de entradas o la tabla de offsets PAK no es válida.");
            }

            long previous = 0L;
            for (long i = 0L; i <= entryCount; i++) {
                long offset = readLittleEndianU32(input, 4L + i * 4L);
                if (offset < tableEnd || offset > file.length() || (i != 0L && offset < previous)) {
                    throw new IOException("El PAK contiene offsets fuera de rango o desordenados.");
                }
                previous = offset;
            }
            if (previous != file.length()) {
                throw new IOException("El último offset PAK no coincide con el tamaño del archivo.");
            }
        }
    }

    private static long readLittleEndianU32(RandomAccessFile input, long offset) throws IOException {
        input.seek(offset);
        long b0 = input.readUnsignedByte();
        long b1 = input.readUnsignedByte();
        long b2 = input.readUnsignedByte();
        long b3 = input.readUnsignedByte();
        return b0 | (b1 << 8) | (b2 << 16) | (b3 << 24);
    }
}
