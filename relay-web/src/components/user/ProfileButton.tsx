import { Modal } from '../../ui/Modal.tsx';
import { Avatar } from '../../ui/Avatar.tsx';
import { useModal } from '../../hooks/useModal.ts';
import { useCurrentUser } from '../../hooks/useCurrentUser.ts';
import { ProfileImageForm } from './ProfileImageForm.tsx';

export function ProfileButton() {
    const me = useCurrentUser();
    const { isOpen, open, close } = useModal();

    return (
        <div>
            <button
                onClick={open}
                title="내 프로필"
                aria-label="내 프로필"
                className="flex size-11 cursor-pointer items-center justify-center rounded-xl transition-opacity hover:opacity-80"
            >
                <Avatar
                    name={me.name}
                    imageUrl={me.imageUrl}
                    className="size-11 rounded-xl text-base"
                />
            </button>
            <Modal open={isOpen} onClose={close}>
                <ProfileImageForm onSuccess={close} />
            </Modal>
        </div>
    );
}
