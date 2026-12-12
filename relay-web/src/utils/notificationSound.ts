let audio: HTMLAudioElement | null = null;

/** 연달아 와도 소리가 겹치지 않도록 하나를 처음부터 다시 재생 */
export function playNotificationSound() {
    audio ??= new Audio('/notification.mp3');
    audio.currentTime = 0;
    // 페이지를 한 번도 클릭하지 않았으면 브라우저가 재생을 막음
    audio.play().catch(() => {});
}
