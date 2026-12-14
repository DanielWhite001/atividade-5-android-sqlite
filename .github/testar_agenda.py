"""Teste de interface para um emulador limpo e descartável do GitHub Actions."""
from pathlib import Path
import re
import struct
import subprocess
import time
import xml.etree.ElementTree as ET

PACOTE = "com.example.atividade5"
PASTA = Path("docs/capturas")
PASTA.mkdir(parents=True, exist_ok=True)


def adb(*args):
    return subprocess.check_output(["adb", *args], timeout=30)


def shell(*args):
    return adb("shell", *args).decode().strip()


def tela():
    for _ in range(5):
        shell("uiautomator", "dump", "/sdcard/agenda.xml")
        try:
            return ET.fromstring(adb("exec-out", "cat", "/sdcard/agenda.xml"))
        except ET.ParseError:
            time.sleep(1)
    raise RuntimeError("Não foi possível ler a interface")


def buscar(raiz, campo):
    return raiz.findall(f".//node[@resource-id='{PACOTE}:id/{campo}']")


def tocar(campo):
    for _ in range(4):
        encontrados = buscar(tela(), campo)
        if encontrados:
            x, y, direita, baixo = map(int, re.findall(r"\d+", encontrados[0].get("bounds")))
            shell("input", "tap", str((x + direita) // 2), str((y + baixo) // 2))
            return
    raise RuntimeError(f"Campo ausente: {campo}")


def capturar(arquivo, paisagem=False):
    time.sleep(0.6)
    assert buscar(tela(), "btnSalvar")
    imagem = adb("exec-out", "screencap", "-p")
    largura, altura = struct.unpack(">II", imagem[16:24])
    assert (largura > altura) == paisagem
    (PASTA / (arquivo + ".png")).write_bytes(imagem)
    print(arquivo, largura, altura, flush=True)


def abrir():
    shell("am", "start", "-W", "-n", PACOTE + "/.MainActivity")
    time.sleep(2)


def conferir():
    for _ in range(4):
        raiz = tela()
        nomes = [n.get("text") for n in buscar(raiz, "tvNome")]
        fones = [n.get("text") for n in buscar(raiz, "tvTelefone")]
        if nomes == sorted(clientes) and fones == [clientes[n] for n in nomes]:
            assert buscar(raiz, "tvTotal")[0].get("text") == str(len(clientes))
            print("Lista conferida", nomes, fones, flush=True)
            return
        time.sleep(1)
    raise AssertionError((nomes, fones, clientes))


clientes = {}
try:
    shell("settings", "put", "system", "user_rotation", "0")
    abrir()
    tocar("btnSalvar")
    assert any(n.get("text") == "Informe o nome" for n in tela().iter())
    capturar("validacao")
    for nome, numero in [("Rita Costa", "71900000001"), ("Ana Lima", "7130000002"),
                         ("Bruno Dias", "71900000003")]:
        tocar("etNome")
        shell("input", "text", nome.replace(" ", "%s"))
        tocar("etTelefone")
        shell("input", "text", numero)
        # O formulário cabe acima do teclado. Voltar encerraria a atividade
        # quando o emulador estiver usando o teclado físico.
        tocar("btnSalvar")
        time.sleep(2.8)
        clientes[nome] = f"({numero[:2]}) {numero[2:-4]}-{numero[-4:]}"
        conferir()
        if len(clientes) == 2:
            capturar("cadastro")
    shell("settings", "put", "system", "user_rotation", "1")
    time.sleep(2)
    conferir()
    capturar("girada", True)
    shell("am", "force-stop", PACOTE)
    assert not shell("pidof " + PACOTE + " || true")
    shell("settings", "put", "system", "user_rotation", "0")
    time.sleep(2)
    abrir()
    conferir()
    capturar("reabertura")
except Exception:
    print([(n.get("package"), n.get("resource-id"), n.get("text"))
           for n in tela().iter()][:50])
    print(shell("logcat", "-d", "-b", "crash")[-2000:])
    raise
