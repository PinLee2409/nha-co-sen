"use client";

import { createContext, useContext } from "react";

// { user, token, sitters, bookings, money, refresh, notify } — xem AdminShell
export const AdminContext = createContext(null);
export const useAdmin = () => useContext(AdminContext);
