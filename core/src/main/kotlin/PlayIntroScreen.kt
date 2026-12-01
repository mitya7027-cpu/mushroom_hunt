// PlayIntroScreen.kt — кинематографичная заставка перед новой игрой.
// Последовательность: белая вспышка (молния) → плавное проявление 0.png (1.5с)
// → плавный переход 0.png → 1.png (1с) → затемнение в чёрный (1с) → PlayScreen.
package ru.triplethall.mushroomhunt

import com.badlogic.gdx.Gdx
import com.badlogic.gdx.ScreenAdapter
import com.badlogic.gdx.graphics.Color
import com.badlogic.gdx.graphics.OrthographicCamera
import com.badlogic.gdx.graphics.Pixmap
import com.badlogic.gdx.graphics.Texture
import com.badlogic.gdx.graphics.g2d.SpriteBatch
import com.badlogic.gdx.utils.viewport.FitViewport

class PlayIntroScreen(private val game: Main) : ScreenAdapter() {

    // Та же виртуальная система координат 900x450, что и в меню.
    private val camera = OrthographicCamera()
    private val viewport = FitViewport(900f, 450f, camera)
    private val batch = SpriteBatch()

    // Кадры заставки: «до» и «после» удара молнии.
    private val img0 = Texture(Gdx.files.internal("menu_bg/0.png"))
    private val img1 = Texture(Gdx.files.internal("menu_bg/1.png"))

    // Однотонная белая текстура 1x1: из неё делаем и вспышку, и затемнение
    // (тинт чёрным + альфа). Генерируется один раз, в render() — только рисование.
    private val solidWhite = makeSolidWhite()

    // Переиспользуемый цвет-тинт: без new в кадре (правило AGENTS.md).
    private val tint = Color()

    // Накопленное время заставки, секунд.
    private var time = 0f

    // Уже перешли на игровой экран (защита от повторного setScreen).
    private var finished = false

    private companion object {
        const val W = 900f
        const val H = 450f
        const val FLASH_TIME = 1.5f   // белая вспышка → 0.png
        const val CROSSFADE_TIME = 1f // 0.png → 1.png
        const val FADEOUT_TIME = 1f   // 1.png → чёрный
    }

    override fun show() {
        // Никакого ввода на заставке: игрок не должен ничего кликать.
        Gdx.input.inputProcessor = null
    }

    override fun render(delta: Float) {
        time += delta
        batch.projectionMatrix = camera.combined
        batch.begin()

        // База — 0.png (в конце финального фейда она уже скрыта чёрным).
        batch.setColor(1f, 1f, 1f, 1f)
        batch.draw(img0, 0f, 0f, W, H)

        when {
            // Фаза 1: белая вспышка резко, затем растворяется в 0.png.
            time < FLASH_TIME -> {
                tint.set(1f, 1f, 1f, 1f - time / FLASH_TIME)
                batch.setColor(tint)
                batch.draw(solidWhite, 0f, 0f, W, H)
            }
            // Фаза 2: 0.png плавно сменяется 1.png.
            time < FLASH_TIME + CROSSFADE_TIME -> {
                tint.set(1f, 1f, 1f, (time - FLASH_TIME) / CROSSFADE_TIME)
                batch.setColor(tint)
                batch.draw(img1, 0f, 0f, W, H)
            }
            // Фаза 3: 1.png плавно уходит в чёрный.
            time < FLASH_TIME + CROSSFADE_TIME + FADEOUT_TIME -> {
                batch.draw(img1, 0f, 0f, W, H)
                tint.set(0f, 0f, 0f, (time - FLASH_TIME - CROSSFADE_TIME) / FADEOUT_TIME)
                batch.setColor(tint)
                batch.draw(solidWhite, 0f, 0f, W, H)
            }
            // Фаза 4: чёрный экран — один раз переключаемся на игру.
            else -> {
                tint.set(0f, 0f, 0f, 1f)
                batch.setColor(tint)
                batch.draw(solidWhite, 0f, 0f, W, H)
                if (!finished) {
                    finished = true
                    game.setScreen(PlayScreen(game))
                }
            }
        }
        batch.end()
    }

    override fun resize(width: Int, height: Int) = viewport.update(width, height, true)

    override fun pause() {}
    override fun resume() {}
    override fun hide() {}

    /** Текстура 1x1 чисто белая — основа для вспышки и затемнения. */
    private fun makeSolidWhite(): Texture {
        val pixmap = Pixmap(1, 1, Pixmap.Format.RGBA8888)
        pixmap.setColor(1f, 1f, 1f, 1f)
        pixmap.drawPixel(0, 0)
        val tex = Texture(pixmap)
        pixmap.dispose()
        return tex
    }

    override fun dispose() {
        img0.dispose()
        img1.dispose()
        solidWhite.dispose()
        batch.dispose()
    }
}
