import React, { useState, useEffect, useRef, useCallback } from 'react';

/**
 * Custom hook implementing useMicrophone matching voice-glow API.
 * Returns { stream, state: 'idle' | 'live' | 'error', start, stop }
 */
export function useMicrophone() {
  const [stream, setStream] = useState(null);
  const [state, setState] = useState('idle');

  const start = useCallback(async () => {
    try {
      const mediaStream = await navigator.mediaDevices.getUserMedia({ audio: true });
      setStream(mediaStream);
      setState('live');
      return mediaStream;
    } catch (err) {
      console.error('Microphone access error:', err);
      setState('error');
      throw err;
    }
  }, []);

  const stop = useCallback(() => {
    if (stream) {
      stream.getTracks().forEach((track) => track.stop());
      setStream(null);
    }
    setState('idle');
  }, [stream]);

  useEffect(() => {
    return () => {
      if (stream) {
        stream.getTracks().forEach((track) => track.stop());
      }
    };
  }, [stream]);

  return { stream, state, start, stop };
}

/**
 * VoiceBeam component matching voice-glow library specifications.
 * Overlays a sound-reactive glow along the bottom edge of its child element.
 */
export function VoiceBeam({
  children,
  type = 'mobile',
  stream = null,
  level = null,
  processing = false,
  colorVariant = 'ocean',
  theme = 'dark',
  strength = 1.0,
  colors = null,
  sensitivity = 1.0,
  className = '',
}) {
  const containerRef = useRef(null);
  const [audioLevel, setAudioLevel] = useState(0);
  const animFrameRef = useRef(null);

  // Audio Stream Analyzer setup
  useEffect(() => {
    if (!stream) {
      setAudioLevel(0);
      return;
    }

    let audioCtx;
    let analyzer;
    let source;

    try {
      const AudioContextClass = window.AudioContext || window.webkitAudioContext;
      if (!AudioContextClass) return;

      audioCtx = new AudioContextClass();
      analyzer = audioCtx.createAnalyser();
      analyzer.fftSize = 256;
      source = audioCtx.createMediaStreamSource(stream);
      source.connect(analyzer);

      const dataArray = new Uint8Array(analyzer.frequencyBinCount);

      const updateLevel = () => {
        analyzer.getByteFrequencyData(dataArray);
        let sum = 0;
        for (let i = 0; i < dataArray.length; i++) {
          sum += dataArray[i];
        }
        const avg = sum / dataArray.length;
        const normalized = Math.min(1.0, (avg / 128.0) * sensitivity);
        setAudioLevel(normalized);
        animFrameRef.current = requestAnimationFrame(updateLevel);
      };

      updateLevel();
    } catch (e) {
      console.warn('Audio Context initialization failed:', e);
    }

    return () => {
      if (animFrameRef.current) cancelAnimationFrame(animFrameRef.current);
      if (audioCtx) audioCtx.close();
    };
  }, [stream, sensitivity]);

  // Level fallback handling (0-1 number or per-frame getter function)
  useEffect(() => {
    if (stream || level === null) return;

    const interval = setInterval(() => {
      const currentLevel = typeof level === 'function' ? level() : level;
      setAudioLevel(Math.min(1.0, Math.max(0, currentLevel)));
    }, 50);

    return () => clearInterval(interval);
  }, [stream, level]);

  // Determine glow color palette based on colorVariant prop
  const getGlowPalette = () => {
    if (colors && Array.isArray(colors) && colors.length > 0) {
      return colors;
    }
    switch (colorVariant) {
      case 'ocean':
        return ['#00E5FF', '#0288D1', '#00BFA5', '#006064'];
      case 'sunset':
        return ['#FF5252', '#FF7043', '#FFB300', '#F57C00'];
      case 'forest':
        return ['#00E676', '#4CAF50', '#1B5E20', '#AEEA00'];
      case 'candy':
        return ['#FF4081', '#E040FB', '#7C4DFF', '#FF80AB'];
      case 'ice':
        return ['#E0F7FA', '#80DEEA', '#26C6DA', '#00ACC1'];
      case 'gold':
        return ['#FFD700', '#FFC107', '#FF8F00', '#FF6F00'];
      case 'mono':
        return ['#FFFFFF', '#B0BEC5', '#78909C', '#37474F'];
      case 'colorful':
      default:
        return ['#00E5FF', '#FF4081', '#7C4DFF', '#FFD700'];
    }
  };

  const palette = getGlowPalette();
  const activeLevel = stream ? audioLevel : typeof level === 'number' ? level : audioLevel;
  const glowHeight = processing ? 12 : Math.max(4, activeLevel * 28);
  const isDark = theme === 'dark' || theme === 'auto';

  return (
    <div
      ref={containerRef}
      className={`relative inline-block w-full ${className}`}
      style={{ opacity: strength }}
    >
      {/* Wrapped Child Content */}
      <div className="relative z-10">{children}</div>

      {/* Sound-Reactive Bottom Edge Glow Beam */}
      <div
        className="absolute left-0 right-0 bottom-0 pointer-events-none z-20 rounded-b-full overflow-hidden transition-all duration-150"
        style={{ height: `${glowHeight + 12}px` }}
      >
        {processing ? (
          /* Processing State: Glowing beam traveling across bottom range */
          <div
            className="w-full h-full animate-pulse"
            style={{
              background: `linear-gradient(90deg, transparent, ${palette[0]}, ${palette[1]}, transparent)`,
              boxShadow: `0 0 20px ${palette[0]}, 0 0 35px ${palette[1]}`,
              animationDuration: '1.2s',
            }}
          />
        ) : (
          /* Live Reactive Audio Glow Beam */
          <div
            className="w-full h-full transition-all duration-100 ease-out"
            style={{
              background: `radial-gradient(ellipse at bottom center, ${palette[0]} 0%, ${palette[1]} 45%, ${palette[2]} 75%, transparent 100%)`,
              opacity: activeLevel > 0.05 ? 0.9 : 0.25,
              transform: `scaleY(${0.3 + activeLevel * 1.4})`,
              filter: `blur(${4 + activeLevel * 8}px) drop-shadow(0 0 ${10 + activeLevel * 20}px ${palette[0]})`,
            }}
          />
        )}
      </div>
    </div>
  );
}

/**
 * VoiceReactiveChatInput Component conforming strictly to Libraries.dev voice-glow specifications.
 */
export default function VoiceReactiveChatInput({ onSendMessage }) {
  const mic = useMicrophone();
  const [inputText, setInputText] = useState('Set a timer for ten minutes and remind me to water the plants');
  const [thinking, setThinking] = useState(false);

  const handleMicClick = async () => {
    if (mic.state === 'live') {
      mic.stop();
      setThinking(true);
      setTimeout(() => {
        setThinking(false);
      }, 3500);
    } else {
      try {
        await mic.start();
      } catch (err) {
        console.error('Failed to start microphone:', err);
      }
    }
  };

  return (
    <div className="w-full max-w-lg mx-auto p-4 bg-[#111317] text-neutral-100 font-sans">
      {/* Live Spoken Text Prompt centered */}
      <div className="text-center py-6 px-4 text-lg font-medium text-neutral-200">
        {mic.state === 'live' ? inputText : thinking ? 'Thinking...' : 'Tap Listen to speak'}
      </div>

      {/* VoiceBeam wrapping action bar with type="mobile", theme="dark", colorVariant="colorful" */}
      <VoiceBeam
        stream={mic.stream}
        processing={thinking}
        type="mobile"
        theme="dark"
        colorVariant="colorful"
      >
        <div className="flex items-center justify-between gap-3 px-4 py-3 bg-[#1E2026]/90 backdrop-blur-md border border-white/10 rounded-full shadow-2xl">
          {/* Agent (auto) Dropdown */}
          <button
            type="button"
            className="flex items-center gap-1.5 px-4 py-2 bg-white/10 hover:bg-white/15 text-neutral-200 text-xs font-semibold rounded-full transition-all"
          >
            <span>Agent (auto)</span>
            <svg className="w-3.5 h-3.5 opacity-70" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
            </svg>
          </button>

          {/* Action Buttons: Mic and Close */}
          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={handleMicClick}
              disabled={thinking}
              aria-label="Microphone"
              className={`w-11 h-11 flex items-center justify-center rounded-full transition-all active:scale-95 ${
                mic.state === 'live'
                  ? 'bg-white/20 text-white border border-white/30 shadow-[0_0_16px_rgba(255,255,255,0.3)] animate-pulse'
                  : thinking
                  ? 'bg-neutral-800 text-cyan-400 cursor-not-allowed'
                  : 'bg-white/10 text-neutral-300 hover:bg-white/15'
              }`}
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path
                  strokeLinecap="round"
                  strokeLinejoin="round"
                  strokeWidth={2}
                  d="M19 11a7 7 0 01-7 7m0 0a7 7 0 01-7-7m7 7v4m0 0H8m4 0h4m-4-8a3 3 0 01-3-3V5a3 3 0 116 0v6a3 3 0 01-3 3z"
                />
              </svg>
            </button>

            <button
              type="button"
              onClick={handleMicClick}
              disabled={thinking}
              aria-label="Close"
              className="w-11 h-11 flex items-center justify-center rounded-full bg-white/10 hover:bg-white/15 text-neutral-300 transition-all active:scale-95"
            >
              <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M6 18L18 6M6 6l12 12" />
              </svg>
            </button>
          </div>
        </div>
      </VoiceBeam>
    </div>
  );
}
