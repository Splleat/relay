export function SpaceRightRail({
    isMemberPanelOpen,
    onToggleMemberPanel,
}: {
    isMemberPanelOpen: boolean;
    onToggleMemberPanel: () => void;
}) {
    return (
        <aside className="flex w-[72px] shrink-0 flex-col items-center gap-2 bg-rail py-3">
            <button
                onClick={onToggleMemberPanel}
                title={isMemberPanelOpen ? '멤버 목록 닫기' : '멤버 목록 열기'}
                aria-label="멤버 목록"
                aria-pressed={isMemberPanelOpen}
                className={`flex size-11 shrink-0 cursor-pointer items-center justify-center transition-all ${
                    isMemberPanelOpen
                        ? 'rounded-xl bg-accent text-accent-fg'
                        : 'rounded-2xl bg-rail-item text-rail-fg hover:rounded-xl hover:text-white'
                }`}
            >
                <svg
                    viewBox="0 0 24 24"
                    className="size-5"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    aria-hidden="true"
                >
                    <circle cx="9" cy="8" r="4" />
                    <path d="M2 21a7 7 0 0 1 14 0" />
                    <path d="M16 4.2a4 4 0 0 1 0 7.6" />
                    <path d="M18 14.5a7 7 0 0 1 4 6.5" />
                </svg>
            </button>
        </aside>
    );
}
