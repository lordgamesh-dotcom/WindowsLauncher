package rocks.gorjan.winboard

import java.util.Locale

/**
 * Portuguese text for the settings screens.
 *
 * The app's text is written in English in the code. When the phone's language is Portuguese,
 * [tr] looks the English up here and returns the Portuguese; anything missing, or any other
 * language, comes back unchanged. Keys are the exact English strings.
 */
object Pt {

    private val isPortuguese: Boolean by lazy { Locale.getDefault().language == "pt" }

    fun tr(text: String): String =
        if (isPortuguese) translations[text] ?: text else text

    private val translations: Map<String, String> = mapOf(
        "theme" to "tema",
        "accent color" to "cor de destaque",
        "languages" to "idiomas",
        "winboard" to "winboard",
        "appearance" to "aparência",
        "typing" to "digitação",
        "gifs" to "gifs",
        "dictation" to "ditado",
        "about" to "sobre",
        "setup" to "configuração",
        "turn WinBoard on" to "ativar o winboard",
        "Android keeps a list of the keyboards a text box may use, and a new one is not on it. this opens that list." to
            "o android mantém uma lista dos teclados que um campo de texto pode usar, e um teclado novo não está nela. isto abre essa lista.",
        "type with WinBoard" to "digitar com o winboard",
        "then choose it" to "depois escolha-o",
        "turning a keyboard on does not start using it. this opens the picker the phone switches keyboards with." to
            "ativar um teclado não faz com que ele seja usado. isto abre o seletor com o qual o celular troca de teclado.",
        "the word under your finger on the suggestion bar, shift while it is on, the letter a hold has landed on. only the Windows Phone keyboard follows it: the rest use the colour their own version of Windows selected things in." to
            "a palavra sob o dedo na barra de sugestões, o shift enquanto estiver ativo, a letra em que um toque longo caiu. só o teclado do Windows Phone segue isso: os outros usam a cor que a versão própria do Windows selecionava.",
        "dark background" to "fundo escuro",
        "black keys with white on them. turn this off for the light theme. only the Windows Phone keyboard follows it - the rest are the colour their own version of Windows was, which was not a thing you could turn over." to
            "teclas pretas com letras brancas. desative para o tema claro. só o teclado do Windows Phone segue isso - os outros têm a cor que a versão própria do Windows tinha, que não era algo que se pudesse trocar.",
        "correct words automatically" to "corrigir palavras automaticamente",
        "a space replaces the word with the keyboard's best guess. suggestions are offered either way, and the first of them is always exactly what you typed." to
            "um espaço troca a palavra pela melhor sugestão do teclado. as sugestões aparecem de qualquer forma, e a primeira delas é sempre exatamente o que você digitou.",
        "capitalise sentences" to "maiúscula no início das frases",
        "shift turns itself on after a full stop, and for the first letter of a field." to
            "o shift se ativa sozinho depois de um ponto final e na primeira letra de um campo.",
        "tap one to try it. the box at the bottom is where you type on it." to
            "toque em um para experimentar. a caixa embaixo é onde você digita.",
        "turn on as many as you like. the globe in the navigation bar moves between them, and the space bar says which one you are typing in." to
            "ative quantos quiser. o globo na barra de navegação alterna entre eles, e a barra de espaço mostra qual você está usando.",
        "suggestions" to "sugestões",
        "no word list" to "sem lista de palavras",
        "dictation via the phone" to "ditado pelo celular",
        "further right is firmer" to "quanto mais à direita, mais forte",
        "vibrate on every key" to "vibrar em cada tecla",
        "the phone's own" to "o do celular",
        "off" to "desligado",
        "sound on every key" to "som em cada tecla",
        "the phone's own keypress click. it plays on silent too, and follows the volume keys rather than the touch sounds setting." to
            "o clique de tecla do próprio celular. toca mesmo no silencioso, e segue as teclas de volume em vez da configuração de sons de toque.",
        "slide from shift and &123" to "deslizar a partir de shift e &123",
        "hold either key to bring up the capitals or the symbols, slide onto the one you want and let go. it is typed, and the keyboard goes back to where it was. letting go without moving still locks shift, or stays on the symbols." to
            "segure uma das teclas para mostrar as maiúsculas ou os símbolos, deslize até a que quiser e solte. ela é digitada, e o teclado volta ao lugar de onde saiu. soltar sem mover ainda trava o shift, ou fica nos símbolos.",
        "show the letter above the key" to "mostrar a letra acima da tecla",
        "a thumb covers the key it is pressing, so the letter appears just above it while the key is held. the key itself lights up either way." to
            "o polegar cobre a tecla que está pressionando, então a letra aparece logo acima dela enquanto a tecla é segurada. a própria tecla acende de qualquer forma.",
        "cursor joystick" to "joystick do cursor",
        "a dot in the gap above the bottom row. hold it and drag to move the cursor through the text. while it is on, sliding the space bar types a space instead of moving the cursor." to
            "um ponto na folga acima da linha de baixo. segure e arraste para mover o cursor pelo texto. enquanto estiver ativo, deslizar a barra de espaço digita um espaço em vez de mover o cursor.",
        "key height" to "altura das teclas",
        "reset" to "redefinir",
        "tap here to try the keyboard while you change these." to
            "toque aqui para testar o teclado enquanto altera estas opções.",
        "type something" to "digite algo",
        "number row" to "linha de números",
        "a row of digits above the letters, so a number is a tap rather than a hold. the keyboard is a little taller for it." to
            "uma linha de dígitos acima das letras, então um número é um toque e não um segurar. o teclado fica um pouco mais alto por causa disso.",
        "shorter bottom row" to "linha de baixo mais curta",
        "nothing on it is a letter, so it does not need a letter's height. the number row follows it. turn this off for even rows." to
            "nada nela é letra, então não precisa da altura de uma letra. a linha de números segue a mesma regra. desative para linhas iguais.",
        "dictate on the phone" to "ditar pelo celular",
        "speech is recognised locally and nothing is sent anywhere. needs a 40 MB language model, downloaded once. turn this off to use the phone's own recogniser, which is usually more accurate and usually not local. about half the languages here have no offline model and use it either way." to
            "a fala é reconhecida localmente e nada é enviado a lugar nenhum. precisa de um modelo de idioma de 40 MB, baixado uma vez. desative para usar o reconhecedor do próprio celular, que costuma ser mais preciso e não é local. cerca da metade dos idiomas daqui não tem modelo offline e usa o do celular de qualquer forma.",
        "hold to show symbols" to "segurar para mostrar símbolos",
        "giphy key" to "chave do giphy",
        "the gif key beside abc searches giphy, which needs a key of your own. tap here to get one - it is free - then paste it in below." to
            "a tecla de gif ao lado de abc pesquisa no giphy, que precisa de uma chave sua. toque aqui para obter uma - é gratuita - e depois cole abaixo.",
        "paste your key here" to "cole sua chave aqui",
        "WinBoard is the Windows Phone 8.1 keyboard, on its own. it belongs to no launcher, reads nothing outside itself, and types into everything." to
            "o winboard é o teclado do Windows Phone 8.1, sozinho. não pertence a nenhum launcher, não lê nada fora de si e digita em tudo.",
        "word lists from the OpenSubtitles frequency lists (CC BY-SA 3.0) and dwyl/english-words. next-word predictions counted from the OpenSubtitles corpus itself, via OPUS. emoji names from Unicode CLDR." to
            "listas de palavras das listas de frequência do OpenSubtitles (CC BY-SA 3.0) e dwyl/english-words. previsões da próxima palavra contadas a partir do próprio corpus do OpenSubtitles, via OPUS. nomes de emoji do Unicode CLDR.",
        "Lime" to "lima",
        "Green" to "verde",
        "Emerald" to "esmeralda",
        "Teal" to "verde-azulado",
        "Cyan" to "ciano",
        "Cobalt" to "cobalto",
        "Indigo" to "índigo",
        "Violet" to "violeta",
        "Pink" to "rosa",
        "Magenta" to "magenta",
        "Crimson" to "carmesim",
        "Red" to "vermelho",
        "Orange" to "laranja",
        "Amber" to "âmbar",
        "Yellow" to "amarelo",
        "Brown" to "marrom",
        "Olive" to "oliva",
        "Steel" to "aço",
        "Mauve" to "malva",
        "Taupe" to "taupe",
        "flat keys in the accent and background chosen below. a pressed key lights up. this is the keyboard the phone had." to
            "teclas planas na cor de destaque e no fundo escolhidos abaixo. uma tecla pressionada acende. este é o teclado que o celular tinha.",
        "beige keys with a raised edge, in Tahoma. a pressed key goes into the screen instead of lighting up, the accent is the navy that version of Windows selected things in, and the symbols key wears the flag." to
            "teclas bege com borda em relevo, em Tahoma. uma tecla pressionada afunda na tela em vez de acender, a cor de destaque é o azul-marinho que essa versão do Windows usava para selecionar itens, e a tecla de símbolos leva a bandeira.",
        "Luna's push button: rounded, outlined in navy and white, and it dips into the blue when pressed. Tahoma, on the pale blue XP put behind the panels in every Explorer window." to
            "o botão do Luna: arredondado, com contorno azul-marinho e branco, e afunda no azul quando pressionado. Tahoma, sobre o azul claro que o XP colocava atrás dos painéis em cada janela do Explorer.",
        "the same keys on the blue of the taskbar itself. louder, and the one XP surface everybody can picture without being reminded of it." to
            "as mesmas teclas no azul da própria barra de tarefas. mais forte, e é a superfície do XP que todo mundo imagina sem precisar ser lembrado.",
        "Aero's push button: the same shape in cool grey, glossed across the top half, and it answers a press by going blue rather than by lighting up. Segoe UI, which is the face Vista introduced." to
            "o botão do Aero: a mesma forma em cinza frio, com brilho na metade de cima, e responde ao toque ficando azul em vez de acender. Segoe UI, a fonte que o Vista introduziu.",
        "English" to "inglês",
        "Windows Phone 8.1" to "Windows Phone 8.1",
        "Windows 98" to "Windows 98",
        "Windows XP" to "Windows XP",
        "Windows XP, taskbar" to "Windows XP, barra de tarefas",
        "Windows Vista" to "Windows Vista",
        "Search emoji" to "pesquisar emoji",
        "Search GIFs" to "pesquisar GIFs",
        "Recent" to "recentes",
        "No emoji found" to "nenhum emoji encontrado",
        "No emoji available" to "nenhum emoji disponível",
        "Searching\u2026" to "pesquisando…",
        "No GIFs found" to "nenhum GIF encontrado",
        "GIFs are not answering" to "os GIFs não estão respondendo",
        "Add a GIPHY key in keyboard settings" to "adicione uma chave do GIPHY nas configurações do teclado",
        "send" to "enviar",
        "next" to "próximo",
        "done" to "concluído",
        "still downloading the speech model" to "ainda baixando o modelo de voz",
        "downloading speech model..." to "baixando modelo de voz...",
        "Nothing on the clipboard" to "nada na área de transferência",
        "that is what you typed" to "isso é o que você digitou",
        "nothing happened" to "nada aconteceu",
        "nothing was there to happen" to "não havia nada para acontecer",
        "just now" to "agora mesmo",
        "1 min ago" to "há 1 min",
        "1 hour ago" to "há 1 hora",
        "2 hours ago" to "há 2 horas",
        "offline dictation has no model for this language" to "o ditado offline não tem modelo para este idioma",
        "the speech model has not been downloaded yet" to "o modelo de voz ainda não foi baixado",
        "the speech model could not be loaded" to "não foi possível carregar o modelo de voz",
        "dictation stopped" to "ditado interrompido",
        "the microphone could not be opened" to "não foi possível abrir o microfone",
        "no speech recogniser is selected on this phone" to "nenhum reconhecedor de voz está selecionado neste celular",
        "no speech recogniser on this phone" to "nenhum reconhecedor de voz neste celular",
        "speech recognition is unavailable" to "o reconhecimento de voz não está disponível",
        "speech recognition could not start" to "o reconhecimento de voz não pôde começar",
        "the microphone is not allowed" to "o microfone não está permitido",
        "no connection for speech recognition" to "sem conexão para o reconhecimento de voz",
        "that language cannot be dictated" to "este idioma não pode ser ditado",
        "speech recognition stopped" to "reconhecimento de voz interrompido",
        "there is no offline model for this language" to "não há modelo offline para este idioma",
        "already downloading" to "já está baixando",
        "the speech model could not be downloaded" to "não foi possível baixar o modelo de voz",
    )
}
