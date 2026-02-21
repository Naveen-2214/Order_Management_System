import { useState } from "react";
import { useAuth } from "../../context/AuthContext";
import { FaRegEye, FaRegEyeSlash, FaUser, FaEnvelope, FaPhone, FaMapMarkerAlt, FaEdit, FaSave, FaTimes } from "react-icons/fa";
import "./ProfilePage.css";

// Profile Page Component
const ProfilePage = () => {
    const { user, updateProfile } = useAuth();

    const [isEditing, setIsEditing] = useState<boolean>(false);
    const [name, setName] = useState<string>(user?.name || "");
    const [email, setEmail] = useState<string>((user && "email" in user ? user.email : "") || "");
    const [phoneNumber, setPhoneNumber] = useState<string>((user && "phoneNumber" in user ? user.phoneNumber : "") || "");
    const [address, setAddress] = useState<string>((user && "address" in user ? user.address : "") || "");
    const [password, setPassword] = useState<string>("");
    const [confirmPassword, setConfirmPassword] = useState<string>("");
    const [showPassword, setShowPassword] = useState<boolean>(false);
    const [showConfirmPassword, setShowConfirmPassword] = useState<boolean>(false);
    const [errors, setErrors] = useState<{ [key: string]: string }>({});
    const [isLoading, setIsLoading] = useState<boolean>(false);
    const [successMessage, setSuccessMessage] = useState<string>("");

    // Handle save action
    const handleSave = async (e: React.FormEvent) => {
        e.preventDefault();
        setErrors({});
        setSuccessMessage("");

        // Validation
        const newErrors: { [key: string]: string } = {};
        if (!name.trim()) newErrors.name = "Name is required";
        if (!email.trim()) newErrors.email = "Email is required";
        if (!phoneNumber.trim()) newErrors.phoneNumber = "Phone number is required";
        if (!address.trim()) newErrors.address = "Address is required";
        if (password && password !== confirmPassword) newErrors.confirmPassword = "Passwords do not match";

        if (Object.keys(newErrors).length > 0) {
            setErrors(newErrors);
            return;
        }

        setIsLoading(true);
        try {
            const updateData: any = {
                email,
                name,
                phoneNumber,
                address,
                role: user?.role
            };
            if (password) {
                updateData.password = password;
            }

            if (user?.role === "CUSTOMER" && "customerId" in user) {
                const data = await updateProfile(user.customerId, updateData);
                localStorage.setItem('user', JSON.stringify({ ...user, ...updateData }));
            } else if (user?.role === "DELIVERY_AGENT" && "deliveryBoyId" in user) {
                await updateProfile(user.deliveryBoyId, updateData);
                localStorage.setItem('user', JSON.stringify({ ...user, ...updateData }));
            }

            setSuccessMessage("Profile updated successfully!");
            setIsEditing(false);
            setPassword("");
            setConfirmPassword("");
        } catch (error: any) {
            setErrors({ general: error.response?.data?.message || "Failed to update profile" });
        } finally {
            setIsLoading(false);
        }
    };

    const handleCancel = () => {
        setIsEditing(false);
        setName(user?.name || "");
        setEmail((user && "email" in user ? user.email : "") || "");
        setPhoneNumber((user && "phoneNumber" in user ? user.phoneNumber : "") || "");
        setAddress((user && "address" in user ? user.address : "") || "");
        setPassword("");
        setConfirmPassword("");
        setErrors({});
        setSuccessMessage("");
    };

    return (
        <div className="profile-page">
            <div className="profile-container">
                <div className="profile-header">
                    <div className="profile-avatar">
                        <FaUser size={50} />
                    </div>
                    <h1>My Profile</h1>
                    <p className="profile-role">{user?.role?.replace('_', ' ').toUpperCase()}</p>
                </div>

                {successMessage && <div className="success-message">{successMessage}</div>}
                {errors.general && <div className="error-message">{errors.general}</div>}

                {!isEditing ? (
                    <div className="profile-view">
                        <div className="profile-info">
                            <div className="info-item">
                                <FaUser className="info-icon" />
                                <div>
                                    <label>Name</label>
                                    <p>{user?.name}</p>
                                </div>
                            </div>
                            <div className="info-item">
                                <FaEnvelope className="info-icon" />
                                <div>
                                    <label>Email</label>
                                    <p>{(user && "email" in user) ? user.email : ''}</p>
                                </div>
                            </div>
                            <div className="info-item">
                                <FaPhone className="info-icon" />
                                <div>
                                    <label>Phone Number</label>
                                    <p>{(user && "phoneNumber" in user) ? user.phoneNumber : ''}</p>
                                </div>
                            </div>
                            {(user && "address" in user) && (
                                <div className="info-item">
                                    <FaMapMarkerAlt className="info-icon" />
                                    <div>
                                        <label>Address</label>
                                        <p>{user.address}</p>
                                    </div>
                                </div>
                            )}
                        </div>
                        <button className="edit-button" onClick={() => setIsEditing(true)}>
                            <FaEdit /> Edit Profile
                        </button>
                    </div>
                ) : (
                    <form className="profile-form" onSubmit={handleSave}>
                        <h2>Edit Profile</h2>

                        <div className="form-group">
                            <label>Name</label>
                            <input
                                type="text"
                                value={name}
                                onChange={e => setName(e.target.value)}
                                className={errors.name ? 'error' : ''}
                            />
                            {errors.name && <span className="field-error">{errors.name}</span>}
                        </div>

                        <div className="form-group">
                            <label>Email</label>
                            <input
                                type="email"
                                value={email}
                                onChange={e => setEmail(e.target.value)}
                                className={errors.email ? 'error' : ''}
                            />
                            {errors.email && <span className="field-error">{errors.email}</span>}
                        </div>

                        <div className="form-group">
                            <label>Phone Number</label>
                            <input
                                type="tel"
                                value={phoneNumber}
                                onChange={e => setPhoneNumber(e.target.value)}
                                className={errors.phoneNumber ? 'error' : ''}
                            />
                            {errors.phoneNumber && <span className="field-error">{errors.phoneNumber}</span>}
                        </div>

                        <div className="form-group">
                            <label>Address</label>
                            <textarea
                                value={address}
                                onChange={e => setAddress(e.target.value)}
                                className={errors.address ? 'error' : ''}
                                rows={3}
                            />
                            {errors.address && <span className="field-error">{errors.address}</span>}
                        </div>

                        <div className="form-group">
                            <label>New Password (leave blank to keep current)</label>
                            <div className="password-input">
                                <input
                                    type={showPassword ? "text" : "password"}
                                    value={password}
                                    onChange={e => setPassword(e.target.value)}
                                    placeholder="Enter new password"
                                />
                                <span
                                    className="eye-icon"
                                    onClick={() => setShowPassword(!showPassword)}
                                    title={showPassword ? "Hide password" : "Show password"}
                                >
                                    {showPassword ? <FaRegEyeSlash /> : <FaRegEye />}
                                </span>
                            </div>
                        </div>

                        <div className="form-group">
                            <label>Confirm New Password</label>
                            <div className="password-input">
                                <input
                                    type={showConfirmPassword ? "text" : "password"}
                                    value={confirmPassword}
                                    onChange={e => setConfirmPassword(e.target.value)}
                                    placeholder="Confirm new password"
                                    className={errors.confirmPassword ? 'error' : ''}
                                />
                                <span
                                    className="eye-icon"
                                    onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                                    title={showConfirmPassword ? "Hide password" : "Show password"}
                                >
                                    {showConfirmPassword ? <FaRegEyeSlash /> : <FaRegEye />}
                                </span>
                            </div>
                            {errors.confirmPassword && <span className="field-error">{errors.confirmPassword}</span>}
                        </div>

                        <div className="form-actions">
                            <button type="submit" className="save-button" disabled={isLoading}>
                                {isLoading ? "Saving..." : <><FaSave /> Save</>}
                            </button>
                            <button type="button" className="cancel-button" onClick={handleCancel}>
                                <FaTimes /> Cancel
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
};

export default ProfilePage;
