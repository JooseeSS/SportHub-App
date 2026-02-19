package com.example.futbolappfinal;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class DrawingView extends View {

    private Path drawPath;
    private Paint drawPaint;    // Rotulador (Cian Neón)
    private Paint fieldPaint;   // Líneas blancas
    private Paint bgPaint;      // Fondo verde césped

    public DrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setupDrawing();
    }

    private void setupDrawing() {
        // 1. Rotulador
        drawPath = new Path();
        drawPaint = new Paint();
        drawPaint.setColor(Color.parseColor("#00E5FF")); // CIAN NEÓN
        drawPaint.setAntiAlias(true);
        drawPaint.setStrokeWidth(10f);
        drawPaint.setStyle(Paint.Style.STROKE);
        drawPaint.setStrokeJoin(Paint.Join.ROUND);
        drawPaint.setStrokeCap(Paint.Cap.ROUND);

        // 2. Líneas del campo
        fieldPaint = new Paint();
        fieldPaint.setColor(Color.WHITE);
        fieldPaint.setStyle(Paint.Style.STROKE);
        fieldPaint.setStrokeWidth(5f);
        fieldPaint.setAntiAlias(true);

        // 3. Fondo
        bgPaint = new Paint();
        bgPaint.setColor(Color.parseColor("#2E7D32")); // VERDE CÉSPED CLÁSICO
        bgPaint.setStyle(Paint.Style.FILL);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        int margin = 30;

        // --- DIBUJAR CAMPO HORIZONTAL ---

        // 1. Fondo verde
        canvas.drawRect(0, 0, width, height, bgPaint);

        // 2. Línea exterior (Banda)
        canvas.drawRect(margin, margin, width - margin, height - margin, fieldPaint);

        // 3. Línea central (Vertical ahora)
        canvas.drawLine(width / 2f, margin, width / 2f, height - margin, fieldPaint);

        // 4. Círculo central
        canvas.drawCircle(width / 2f, height / 2f, height / 5f, fieldPaint);

        // 5. Áreas (Izquierda y Derecha)
        float areaDepth = width / 6f;  // Profundidad del área hacia el centro
        float areaWidth = height / 2.5f; // Ancho del área (de poste a poste aprox)
        float areaTop = (height - areaWidth) / 2f;
        float areaBottom = areaTop + areaWidth;

        // Área Izquierda
        canvas.drawRect(margin, areaTop, margin + areaDepth, areaBottom, fieldPaint);

        // Área Derecha
        canvas.drawRect(width - margin - areaDepth, areaTop, width - margin, areaBottom, fieldPaint);

        // --- DIBUJOS DEL USUARIO ---
        canvas.drawPath(drawPath, drawPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float touchX = event.getX();
        float touchY = event.getY();

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                drawPath.moveTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_MOVE:
                drawPath.lineTo(touchX, touchY);
                break;
            case MotionEvent.ACTION_UP:
                break;
            default:
                return false;
        }
        invalidate();
        return true;
    }

    public void clearCanvas() {
        drawPath.reset();
        invalidate();
    }
}