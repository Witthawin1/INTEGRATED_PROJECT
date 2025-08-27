const activateEmail = async (token) => {
try {
    const response = await fetch(`${import.meta.env.VITE_VERIFY_URL_2}/users/verify-email?token=${token}`, {
      method: "GET",
    });
    return response;
  } catch (error) {
    throw error;
  }
}

export {activateEmail}
