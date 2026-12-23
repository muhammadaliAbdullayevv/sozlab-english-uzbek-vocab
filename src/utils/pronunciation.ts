import { TtsAccent } from '../types/vocab';

export function speakEnglish(
  text: string,
  accent: TtsAccent = TtsAccent.US,
  slow = false
): void {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = accent;
    utterance.rate = slow ? 0.72 : 1.0;

    const voices = window.speechSynthesis.getVoices();
    const exactVoice = voices.find((v) => v.lang.toLowerCase() === accent.toLowerCase());
    const fallbackVoice = voices.find((v) => v.lang.toLowerCase().startsWith('en'));
    if (exactVoice) {
      utterance.voice = exactVoice;
    } else if (fallbackVoice) {
      utterance.voice = fallbackVoice;
    }
    window.speechSynthesis.speak(utterance);
  } catch {
    // Ignore speech synthesis errors in restricted environments
  }
}
