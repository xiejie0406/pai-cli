import { create } from 'zustand'
import type { RuntimeStatus } from '../types/runtime'

type UiState = {
  activeSessionId: string | null
  runtimeStatus: RuntimeStatus
  rightPanelOpen: boolean
  setActiveSessionId: (id: string | null) => void
  setRuntimeStatus: (status: RuntimeStatus) => void
  setRightPanelOpen: (open: boolean) => void
}

export const useUiStore = create<UiState>((set) => ({
  activeSessionId: null,
  runtimeStatus: 'disconnected',
  rightPanelOpen: true,
  setActiveSessionId: (id) => set({ activeSessionId: id }),
  setRuntimeStatus: (status) => set({ runtimeStatus: status }),
  setRightPanelOpen: (open) => set({ rightPanelOpen: open })
}))
