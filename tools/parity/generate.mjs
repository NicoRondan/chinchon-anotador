#!/usr/bin/env node
// Oráculo de paridad: ejecuta el <script> ORIGINAL de reference/chinchon-original.html
// (sin modificarlo) dentro de un DOM falso mínimo, lo maneja con clicks simulados
// siguiendo guiones aleatorios (semilla fija) y vuelca el estado que el propio
// script guarda en localStorage después de cada paso.
//
// Uso:  node tools/parity/generate.mjs [--scripts N] [--seed S] [--files F]
// Salida: core/src/test/resources/parity/games-XX.json
//
// El test Kotlin ParityOracleTest reproduce cada paso con GameEngine y compara.

import fs from "node:fs";
import path from "node:path";
import { fileURLToPath } from "node:url";

const here = path.dirname(fileURLToPath(import.meta.url));
const root = path.resolve(here, "..", "..");
const htmlPath = path.join(root, "reference", "chinchon-original.html");
const outDir = path.join(root, "core", "src", "test", "resources", "parity");

function arg(name, def) {
  const i = process.argv.indexOf("--" + name);
  return i > 0 ? Number(process.argv[i + 1]) : def;
}
const N_SCRIPTS = arg("scripts", 220);
const SEED = arg("seed", 20261220);
const N_FILES = arg("files", 4);
const MAX_STEPS = arg("steps", 34);

const html = fs.readFileSync(htmlPath, "utf8");
const m = html.match(/<script>([\s\S]*?)<\/script>/);
if (!m) throw new Error("No se encontró el <script> en " + htmlPath);
const SOURCE = m[1];
const KEY = "chinchon-anotador-v2";

// ---------- RNG determinista ----------
function mulberry32(a) {
  return function () {
    a |= 0; a = (a + 0x6d2b79f5) | 0;
    let t = Math.imul(a ^ (a >>> 15), 1 | a);
    t = (t + Math.imul(t ^ (t >>> 7), 61 | t)) ^ t;
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

// ---------- Una instancia de la app original sobre un DOM falso ----------
function boot(clock) {
  const store = new Map();
  const dom = { names: [], inputs: {}, radios: {} }; // lo que "hay tipeado" en pantalla
  const handlers = {};
  let htmlText = "", renderedAt = null;
  const appEl = {
    get innerHTML() { return htmlText; },
    set innerHTML(v) { htmlText = v; renderedAt = clock.now; },
    addEventListener(type, fn) { handlers[type] = fn; },
  };
  const document = {
    hidden: false,
    head: { appendChild() {} },
    getElementById(id) { return id === "app" ? appEl : null; }, // t-total / t-round: no hacen falta
    createElement() { return { setAttribute() {} }; },
    addEventListener() {},
    querySelectorAll(sel) {
      if (sel === ".name-input") return dom.names.map((v) => ({ value: v }));
      throw new Error("querySelectorAll inesperado: " + sel);
    },
    querySelector(sel) {
      let mm;
      if ((mm = sel.match(/^\[data-round-input="(.+)"\]$/))) {
        const id = mm[1];
        return { value: Object.prototype.hasOwnProperty.call(dom.inputs, id) ? dom.inputs[id] : "", focus() {} };
      }
      if ((mm = sel.match(/^input\[name="re-(.+)"\]:checked$/))) {
        const id = mm[1];
        return Object.prototype.hasOwnProperty.call(dom.radios, id) ? { value: dom.radios[id] } : null;
      }
      if (sel === ".modal") return null;
      if (sel === '[data-action="confirm-reentry"]') return null;
      throw new Error("querySelector inesperado: " + sel);
    },
  };
  const localStorage = {
    getItem(k) { return store.has(k) ? store.get(k) : null; },
    setItem(k, v) { store.set(k, String(v)); },
  };
  const history = { replaceState() {} };
  const location = { hash: "", href: "file:///chinchon.html", protocol: "file:", replace() {} };
  const navigator = {};
  class FakeDate extends Date { static now() { return clock.now; } }
  class Blob { constructor() {} }
  const URL = { createObjectURL() { return "blob:x"; } };
  const setInterval = () => 1;
  const clearInterval = () => {};

  const fn = new Function(
    "document", "localStorage", "history", "location", "navigator", "Date", "Blob", "URL", "setInterval", "clearInterval",
    SOURCE
  );
  fn(document, localStorage, history, location, navigator, FakeDate, Blob, URL, setInterval, clearInterval);

  function click(action, attrs = {}) {
    const el = { getAttribute(n) { return n === "data-action" ? action : (attrs[n] ?? null); } };
    handlers.click({ target: { closest() { return el; } } });
  }
  function state() {
    const raw = store.get(KEY);
    // Antes del primer save() el estado es freshSetupState().
    return raw ? JSON.parse(raw) : {
      phase: "setup", players: [], rounds: [], outCounter: 0, winnerId: null, pending: null, setupNames: ["", ""],
      dealerId: null, startedAt: null, roundStartedAt: null, finishedAt: null,
    };
  }
  // Lo que el original muestra en pantalla (orden del tablero, punteros, posiciones, relojes),
  // leído del HTML que generó render(). Sirve de oráculo para las vistas derivadas.
  function view() {
    const h = htmlText, v = {};
    const all = (re) => [...h.matchAll(re)];
    const board = all(/<div class="pcard ([^"]*)"><div class="pc-top"><span class="pname"><span class="pn-text">(.*?)<\/span>.*?<span class="pscore">(-?\d+)<\/span>/g);
    if (board.length) {
      v.board = board.map((x) => ({ name: x[2], total: Number(x[3]), lead: /\blead\b/.test(x[1]), out: /\bout\b/.test(x[1]) }));
    }
    const st = all(/<span class="s-name">(.*?)<\/span><span class="s-total">(-?\d+)<\/span>/g);
    if (st.length) v.standings = st.map((x) => ({ name: x[1], total: Number(x[2]) }));
    let mm;
    if (renderedAt === clock.now) {
      if ((mm = h.match(/id="t-total">([^<]*)</))) v.tTotal = mm[1];
      if ((mm = h.match(/id="t-round">([^<]*)</))) v.tRound = mm[1];
    }
    if ((mm = h.match(/<span class="dealer-v">(.*?)<\/span>/))) v.dealer = mm[1];
    if ((mm = h.match(/<h1 class="win-name">(.*?)<\/h1>/))) v.winner = mm[1];
    if ((mm = h.match(/class="win-time">\u23F1 dur\u00F3 ([0-9:]+) /))) v.winTime = mm[1];
    return v;
  }
  return { dom, click, state, view };
}

// ---------- Generación de guiones ----------
const NAME_POOL = [
  "Ana", "Beto", "Caro", "Dani", "Eze", "Fede", "Gabi", "Hugo", "Ine", "Juli", "Kari", "Lucho", "Meli", "Nico",
  "Ñato", "José María", "  Tincho  ", "\tPipi\n", "El Tío", "Abuela Chicha", "Ana", "ana", "X", "12345678901234567890",
  "<b>Tito</b>", "O'Higgins", "\"Comillas\"", "Lú & Cía", "🂠 Mazo", "\u00A0Nbsp\u00A0", "\uFEFFBom",
];
const BLANKS = ["", "", " ", "   ", "\t", "\u00A0"];
const WEIRD_INPUTS = [
  "", "", " ", "0", "-0", "+7", " 12 ", "2.5", "-2.5", "0.5", "-0.5", "1.49", "-10.5", ".5", "5.", "1e1", "1e2", "-1e1",
  "abc", "12px", "1,5", "1_0", "0x10", "0b101", "0o17", "-0x10", "Infinity", "-Infinity", "NaN", "1e400", "--5", "5-",
  "007", "1 2", "٣", "99999", "-5000", "1000000", "100", "101", "-100",
];

function genScript(rnd, index) {
  const pick = (arr) => arr[Math.floor(rnd() * arr.length)];
  const int = (a, b) => a + Math.floor(rnd() * (b - a + 1));
  const chance = (p) => rnd() < p;

  // Perfil del guion: cambia la "forma" de las partidas.
  const profile = pick(["normal", "normal", "normal", "bajo", "alto", "caos", "chinchon", "limite"]);
  const clock = { now: chance(0.06) ? 0 : 1_700_000_000_000 + int(0, 10_000_000) };
  const app = boot(clock);
  const steps = [];
  const startNow = clock.now;

  function record(op, args) {
    steps.push({ op, ...args, now: clock.now, state: slim(app.state()), view: app.view() });
  }
  function tick() {
    const r = rnd();
    if (r < 0.08) return;                              // dos acciones en el mismo milisegundo
    if (r < 0.75) clock.now += int(1, 240_000);        // segundos / minutos
    else if (r < 0.97) clock.now += int(240_000, 1_500_000);
    else clock.now += int(3_600_000, 9_000_000);       // partidas de más de una hora
  }
  function randomNames(count) {
    const names = [];
    for (let i = 0; i < count; i++) names.push(chance(0.14) ? pick(BLANKS) : pick(NAME_POOL));
    return names;
  }
  function scoreInput(total) {
    const r = rnd();
    if (profile === "caos" && r < 0.35) return pick(WEIRD_INPUTS);
    if (r < 0.04) return pick(WEIRD_INPUTS);
    if (r < 0.14) return "";             // sin cargar = 0
    if (r < 0.22) return "0";            // cerró
    if (r < (profile === "chinchon" ? 0.5 : 0.27)) return "-10"; // chinchón
    if (profile === "limite" && r < 0.6) return String(100 - total + int(-2, 2)); // roza el 100 justo
    if (profile === "bajo") return String(int(1, 12));
    if (profile === "alto") return String(int(15, 70));
    if (r < 0.9) return String(int(1, 40));
    if (r < 0.97) return String(int(41, 120));
    return String(int(-30, 400));
  }

  const targetSteps = int(8, MAX_STEPS);
  let guard = 0;
  while (steps.length < targetSteps && guard++ < 400) {
    const s = app.state();
    tick();

    if (s.phase === "setup") {
      const shown = (s.setupNames && s.setupNames.length >= 2) ? s.setupNames.length : 2;
      // El usuario retipea (o no) los casilleros visibles antes de tocar un botón.
      const names = chance(0.25) && s.setupNames ? s.setupNames.slice(0, shown) : randomNames(shown);
      app.dom.names = names;
      const r = rnd();
      const wanted = int(2, 8);
      if (shown < 8 && (shown < wanted ? r < 0.6 : r < 0.1)) {
        app.click("add-player");
        record("addPlayer", { names });
      } else if (shown > 2 && r < 0.75 && chance(0.3)) {
        const idx = int(0, shown - 1);
        app.click("remove-player", { "data-index": String(idx) });
        record("removePlayer", { names, index: idx });
      } else {
        app.click("start-game");
        record("startGame", { names });
      }
      continue;
    }

    if (s.phase === "finished") {
      const r = rnd();
      if (r < 0.45) { app.click("rematch"); record("rematch", {}); }
      else if (r < 0.8) { app.click("undo"); record("undo", {}); }
      else {
        app.click("new-game"); // siempre hay rondas: pide confirmación
        if (chance(0.7)) { app.click("confirm-yes"); record("newGame", {}); }
        else { app.click("confirm-no"); record("noop", {}); }
      }
      continue;
    }

    // phase === "playing"
    if (!s.dealerId) {
      if (chance(0.06)) { app.click("new-game"); record("newGame", {}); } // "Salir": sin rondas no pregunta
      else {
        const id = pick(s.players).id;
        app.click("pick-dealer", { "data-id": id });
        record("chooseDealer", { id });
      }
      continue;
    }

    if (s.pending) {
      const r = rnd();
      if (r < 0.1) { app.click("cancel-pending"); record("cancelPending", {}); continue; }
      if (r < 0.14) { app.click("undo"); record("undo", {}); continue; }
      if (r >= 0.18) {
        const decisions = {};
        const incomplete = chance(0.08);
        const bias = rnd();
        s.pending.bustees.forEach((id, i) => {
          if (incomplete && (i === 0 || chance(0.5))) return; // radio sin marcar
          decisions[id] = chance(bias);
        });
        app.dom.radios = {};
        for (const id of Object.keys(decisions)) app.dom.radios[id] = decisions[id] ? "in" : "out";
        app.click("confirm-reentry");
        app.dom.radios = {};
        record("confirmReentry", { decisions });
        continue;
      }
      // (0.14..0.18) cae abajo: "Sumar ronda" con el modal abierto (Enter en un casillero).
    } else {
      const r = rnd();
      if (s.rounds.length > 0 && r < 0.07) { app.click("undo"); record("undo", {}); continue; }
      if (r >= 0.07 && r < 0.09) {
        app.click("new-game");
        if (s.rounds.length === 0) { record("newGame", {}); continue; }
        if (chance(0.5)) { app.click("confirm-yes"); record("newGame", {}); }
        else { app.click("confirm-no"); record("noop", {}); }
        continue;
      }
    }

    // Sumar ronda
    const inputs = {};
    s.players.filter((p) => p.status === "active").forEach((p) => { inputs[p.id] = scoreInput(p.total); });
    app.dom.inputs = inputs;
    app.click("sum-round");
    app.dom.inputs = {};
    record("sumRound", { inputs });
  }

  // El último paso lleva el estado completo (todas las rondas).
  const final = app.state();
  return { id: index, profile, startNow, steps, final };
}

// Estado "liviano" por paso: todo menos las rondas viejas (que no cambian y se
// verifican completas en `final`): sólo cantidad de rondas + la última.
function slim(st) {
  const { rounds, ...rest } = st;
  return { ...rest, roundCount: rounds.length, lastRound: rounds.length ? rounds[rounds.length - 1] : null };
}

// ---------- Main ----------
const rnd = mulberry32(SEED);
const scripts = [];
for (let i = 0; i < N_SCRIPTS; i++) scripts.push(genScript(rnd, i));

fs.mkdirSync(outDir, { recursive: true });
for (const f of fs.readdirSync(outDir)) if (/^games-\d+\.json$/.test(f)) fs.unlinkSync(path.join(outDir, f));
const per = Math.ceil(scripts.length / N_FILES);
let totalSteps = 0, bytes = 0;
const stats = { sumRound: 0, pendings: 0, finished: 0, allOut: 0 };
for (const sc of scripts) {
  totalSteps += sc.steps.length;
  for (const st of sc.steps) {
    if (st.op === "sumRound") stats.sumRound++;
    if (st.op === "sumRound" && st.state.pending) stats.pendings++;
    if (st.state.phase === "finished" && (st.op === "sumRound" || st.op === "confirmReentry")) {
      stats.finished++;
      if (st.state.players.every((p) => p.status === "out")) stats.allOut++;
    }
  }
}
for (let f = 0; f < N_FILES; f++) {
  const chunk = scripts.slice(f * per, (f + 1) * per);
  if (!chunk.length) continue;
  const body = JSON.stringify({ generator: "tools/parity/generate.mjs", seed: SEED, scripts: chunk });
  const file = path.join(outDir, "games-" + String(f + 1).padStart(2, "0") + ".json");
  fs.writeFileSync(file, body + "\n");
  bytes += body.length;
}
console.log(`guiones=${scripts.length} pasos=${totalSteps} rondas=${stats.sumRound} reenganches-preguntados=${stats.pendings} ` +
  `finales=${stats.finished} todos-afuera=${stats.allOut} bytes=${bytes}`);
