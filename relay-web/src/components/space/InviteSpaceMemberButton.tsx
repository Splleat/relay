import { Modal } from '../../ui/Modal.tsx';
import { InviteSpaceMemberForm } from './InviteSpaceMemberForm.tsx';
import { useModal } from '../../hooks/useModal.ts';

export function InviteSpaceMemberButton({
    spaceId,
    onSuccess,
}: {
    spaceId: string;
    onSuccess: () => void;
}) {
    const { isOpen, open, close } = useModal();

    const handleInvite = () => {
        onSuccess();
        close();
    };

    return (
        <div>
            <button
                onClick={open}
                title="멤버 초대"
                aria-label="멤버 초대"
                className="flex size-7 shrink-0 cursor-pointer items-center justify-center rounded-md text-muted transition-colors hover:bg-hover hover:text-fg"
            >
                <svg
                    viewBox="0 0 24 24"
                    className="size-4"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                    aria-hidden="true"
                >
                    <circle cx="9" cy="8" r="4" />
                    <path d="M2 21a7 7 0 0 1 14 0" />
                    <path d="M19 8v6" />
                    <path d="M16 11h6" />
                </svg>
            </button>
            <Modal open={isOpen} onClose={close}>
                <InviteSpaceMemberForm
                    onInvite={handleInvite}
                    spaceId={spaceId}
                />
            </Modal>
        </div>
    );
}
