/*
 * Copyright (c) 2026 EIDO AUTOMATION S.L.
 * All rights reserved.
 *
 * Purpose: Provide shorten ai video for EIDO Select.
 * Responsibility: Run the named engineering workflow with explicit inputs and observable results.
 */

/* Local browser codecs only: no downloads, remote services, or synthetic app frames. */
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');

(async () => {
  const source = path.resolve(process.env.EIDO_SOURCE_VIDEO || '.tools/ai-recording-original.mp4');
  const report = path.resolve('docs/engineering/ai-video');
  const browser = await chromium.launch({
    executablePath: process.env.EIDO_BROWSER,
    headless: true,
    args: ['--autoplay-policy=no-user-gesture-required', '--disable-background-timer-throttling'],
  });
  try {
    const page = await browser.newPage();
    await page.setContent(
      '<html><body style="margin:0;background:#0b0d10"><canvas id="output"></canvas></body></html>'
    );
    const result = await page.evaluate(async (base64) => {
      const video = document.createElement('video');
      video.muted = true;
      video.playsInline = true;
      const sourceBytes = Uint8Array.from(atob(base64), c => c.charCodeAt(0));
      video.src = URL.createObjectURL(new Blob([sourceBytes], { type: 'video/mp4' }));
      await new Promise((resolve, reject) => { video.onloadeddata = resolve; video.onerror = reject; });
      const positioned = new Promise(resolve => { video.onseeked = resolve; });
      video.currentTime = 14;
      await positioned;
      const canvas = document.querySelector('#output');
      canvas.width = 720;
      canvas.height = 1664;
      const context = canvas.getContext('2d');
      const mime = ['video/mp4;codecs=avc1.42001E', 'video/mp4', 'video/webm;codecs=vp9', 'video/webm;codecs=vp8']
        .find(type => MediaRecorder.isTypeSupported(type));
      if (!mime) throw new Error('No supported local video encoder');
      const stream = canvas.captureStream(30);
      const recorder = new MediaRecorder(stream, { mimeType: mime, videoBitsPerSecond: 3000000 });
      const parts = [];
      recorder.ondataavailable = event => { if (event.data.size) parts.push(event.data); };
      const stopped = new Promise(resolve => { recorder.onstop = resolve; });
      let active = true;
      /** Draws actual captured frames and a visible time-compression disclosure; never invents app output. */
      function draw() {
        const fast = video.currentTime >= 18 && video.currentTime < 78;
        video.playbackRate = fast ? 10 : 1;
        context.drawImage(video, 0, 0, 720, 1600);
        context.fillStyle = '#10171a';
        context.fillRect(0, 1600, 720, 64);
        context.fillStyle = fast ? '#71ddbc' : '#ecf2f0';
        context.font = '22px Arial';
        context.textAlign = 'center';
        const disclosure = fast ? 'Espera abreviada ×10' : 'Vídeo editado · consulta y resultado a velocidad real';
        context.fillText(disclosure, 360, 1640);
        if (active) requestAnimationFrame(draw);
      }
      draw();
      recorder.start(500);
      const ended = new Promise(resolve => { video.onended = resolve; });
      await video.play();
      await ended;
      active = false;
      recorder.stop();
      await stopped;
      stream.getTracks().forEach(track => track.stop());
      const blob = new Blob(parts, { type: mime });
      const encoded = await new Promise(resolve => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result.split(',')[1]);
        reader.readAsDataURL(blob);
      });
      return {
        encoded, mime, sourceDuration: video.duration, sourceStart: 14, waitingInterval: [18, 78], waitingSpeed: 10
      };
    }, fs.readFileSync(source).toString('base64'));
    const extension = result.mime.startsWith('video/mp4') ? 'mp4' : 'webm';
    const destination = path.resolve(`docs/demos/EIDO-Select-IA-resumen-es.${extension}`);
    fs.writeFileSync(destination, Buffer.from(result.encoded, 'base64'));
    delete result.encoded;
    result.output = path.basename(destination);
    result.bytes = fs.statSync(destination).size;
    fs.writeFileSync(path.join(report, 'edit.json'), JSON.stringify(result, null, 2));
    console.log(JSON.stringify(result));
    console.log(destination);
  } finally {
    await browser.close();
  }
})().catch(error => { console.error(error); process.exitCode = 1; });
