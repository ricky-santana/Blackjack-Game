import type { GameFinalResult } from '../types/api';

let audioCtx: AudioContext | null = null;

function getAudioContext(): AudioContext | null {
  if (typeof window === 'undefined') return null;
  const AudioContextCtor =
    window.AudioContext ||
    (window as unknown as { webkitAudioContext?: typeof AudioContext }).webkitAudioContext;
  if (!AudioContextCtor) return null;

  if (!audioCtx) {
    audioCtx = new AudioContextCtor();
  }
  if (audioCtx.state === 'suspended') {
    void audioCtx.resume();
  }
  return audioCtx;
}

function playTone(
  frequency: number,
  duration: number,
  options: { type?: OscillatorType; gain?: number; delay?: number } = {},
) {
  const ctx = getAudioContext();
  if (!ctx) return;

  const { type = 'sine', gain = 0.05, delay = 0 } = options;
  const now = ctx.currentTime + delay;

  const osc = ctx.createOscillator();
  const amp = ctx.createGain();
  osc.type = type;
  osc.frequency.setValueAtTime(frequency, now);

  amp.gain.setValueAtTime(0.0001, now);
  amp.gain.exponentialRampToValueAtTime(gain, now + 0.015);
  amp.gain.exponentialRampToValueAtTime(0.0001, now + duration);

  osc.connect(amp);
  amp.connect(ctx.destination);
  osc.start(now);
  osc.stop(now + duration + 0.02);
}

export function playCardSound(enabled: boolean) {
  if (!enabled) return;
  playTone(540, 0.06, { type: 'triangle', gain: 0.04 });
  playTone(720, 0.05, { type: 'sine', gain: 0.025, delay: 0.03 });
}

export function playStandSound(enabled: boolean) {
  if (!enabled) return;
  playTone(320, 0.08, { type: 'triangle', gain: 0.045 });
}

export function playResultSound(result: GameFinalResult | null, enabled: boolean) {
  if (!enabled || !result) return;

  switch (result) {
    case 'PLAYER_BLACKJACK':
      playTone(523.25, 0.14, { type: 'triangle', gain: 0.06, delay: 0 });
      playTone(659.25, 0.14, { type: 'triangle', gain: 0.06, delay: 0.09 });
      playTone(783.99, 0.18, { type: 'triangle', gain: 0.065, delay: 0.18 });
      playTone(1046.5, 0.34, { type: 'sine', gain: 0.07, delay: 0.27 });
      break;
    case 'PLAYER_WINS':
      playTone(523.25, 0.14, { type: 'triangle', gain: 0.05, delay: 0 });
      playTone(659.25, 0.24, { type: 'sine', gain: 0.055, delay: 0.1 });
      break;
    case 'DRAW':
      playTone(440, 0.12, { type: 'sine', gain: 0.04, delay: 0 });
      playTone(440, 0.16, { type: 'sine', gain: 0.035, delay: 0.13 });
      break;
    case 'DEALER_WINS':
      playTone(311.13, 0.16, { type: 'triangle', gain: 0.045, delay: 0 });
      playTone(233.08, 0.26, { type: 'sine', gain: 0.045, delay: 0.12 });
      break;
  }
}
