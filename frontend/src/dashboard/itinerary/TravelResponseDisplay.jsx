import React, {useState} from 'react';
import styles from './ItineraryPage.module.css';

const Icons = {
    MapPin: () => <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"/><circle cx="12" cy="10" r="3"/></svg>,
    Home: () => <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><polyline points="9 22 9 12 15 12 15 22"/></svg>,
    Car: () => <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><rect x="1" y="3" width="15" height="13" rx="2" ry="2"/><line x1="16" y1="8" x2="20" y2="8"/><line x1="16" y1="16" x2="23" y2="16"/><line x1="16" y1="12" x2="23" y2="12"/></svg>,
    Camera: () => <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z"/><circle cx="12" cy="13" r="4"/></svg>,
    Clock: () => <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>,
    Euro: () => <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M19 6.5a8.8 8.8 0 0 0-14 0"/><path d="M19 17.5a8.8 8.8 0 0 1-14 0"/><line x1="5" y1="12" x2="16" y2="12"/></svg>,
    ExternalLink: () => <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/><polyline points="15 3 21 3 21 9"/><line x1="10" y1="14" x2="21" y2="3"/></svg>,
    ChevronUp: () => <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><polyline points="18 15 12 9 6 15"/></svg>,
    Info: () => <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>
};

export default function TravelResponseDisplay({ data }) {
    if (!data || !data.days) {
        return null;
    }

    const tripData = data;
    // eslint-disable-next-line react-hooks/rules-of-hooks
    const [expandedItem, setExpandedItem] = useState(null);

    const getItemIcon = (type) => {
        switch(type) {
            case 'TRANSPORTATION': return <Icons.Car />;
            case 'ACCOMMODATION': return <Icons.Home />;
            case 'ACTIVITY': return <Icons.Camera />;
            default: return <Icons.MapPin />;
        }
    };

    const getItemChipClass = (type) => {
        switch(type) {
            case 'TRANSPORTATION': return styles.chipTransport;
            case 'ACCOMMODATION': return styles.chipAccommodation;
            case 'ACTIVITY': return styles.chipActivity;
            default: return '';
        }
    };

    const getItemIconBoxClass = (type) => {
        switch(type) {
            case 'TRANSPORTATION': return styles.iconTransport;
            case 'ACCOMMODATION': return styles.iconAccommodation;
            case 'ACTIVITY': return styles.iconActivity;
            default: return '';
        }
    };

    const renderNarrative = (narrative, items) => {
        if (!narrative) return null;

        const parts = [];
        let lastIndex = 0;
        const regex = /\{\{([^}]+)\}\}/g;
        let match;

        while ((match = regex.exec(narrative)) !== null) {
            if (match.index > lastIndex) {
                parts.push({
                    type: 'text',
                    content: narrative.substring(lastIndex, match.index)
                });
            }

            // Find the referenced item
            const itemId = match[1];
            const item = items.find(i => i.id === itemId);

            if (item) {
                parts.push({
                    type: 'button',
                    item: item
                });
            } else {
                parts.push({
                    type: 'text',
                    content: match[1]
                });
            }

            lastIndex = match.index + match[0].length;
        }

        // Add remaining text
        if (lastIndex < narrative.length) {
            parts.push({
                type: 'text',
                content: narrative.substring(lastIndex)
            });
        }

        return parts.map((part, idx) => {
            if (part.type === 'button') {
                const isActive = expandedItem === part.item.id;
                return (
                    <button
                        key={idx}
                        onClick={() => setExpandedItem(isActive ? null : part.item.id)}
                        className={`${styles.itemChip} ${getItemChipClass(part.item.itemType)}`}
                        style={{
                            opacity: (expandedItem && !isActive) ? 0.6 : 1,
                            transform: isActive ? 'scale(1.05)' : 'none',
                            boxShadow: isActive ? '0 0 0 2px rgba(110, 179, 159, 0.4)' : 'none'
                        }}
                    >
                        {getItemIcon(part.item.itemType)}
                        <span style={{ textDecoration: 'underline', textUnderlineOffset: '2px' }}>
                            {part.item.displayName}
                        </span>
                    </button>
                );
            }
            return <span key={idx}>{part.content}</span>;
        });
    };

    return (
        <div style={{ width: '100%', maxWidth: '100%' }}>
            {/* Trip Header */}
            <div className={styles.tripTitleCard}>
                <h1 className={styles.tripTitle}>{tripData.tripTitle || "Your Itinerary"}</h1>
                <p className={styles.tripSubtitle}>
                    {tripData.days ? `${tripData.days.length}-day journey` : 'A personalized travel plan'}
                </p>
            </div>

            {/* Days Loop */}
            {tripData.days.map((day, dayIdx) => (
                <div key={dayIdx} className={styles.dayContainer}>
                    {/* Day Header */}
                    <div className={styles.dayHeader}>
                        <div className={styles.dayNumberBadge}>
                            {day.dayNumber}
                        </div>
                        <h2 className={styles.dayTitle}>{day.title}</h2>
                    </div>

                    <div className={styles.dayBody}>
                        {/* Narrative Text */}
                        <div className={styles.narrativeText}>
                            {renderNarrative(day.narrative, day.items)}
                        </div>

                        {/* Expanded Details Card */}
                        {day.items.map((item) => (
                            expandedItem === item.id && (
                                <div key={item.id} className={styles.detailsCard}>
                                    <div className={styles.detailsHeader}>
                                        <div className={styles.detailsTitleGroup}>
                                            <div className={`${styles.detailsIconBox} ${getItemIconBoxClass(item.itemType)}`}>
                                                {getItemIcon(item.itemType)}
                                            </div>
                                            <div>
                                                <h3 className={styles.detailsName}>{item.details.name}</h3>
                                                <p className={styles.detailsType}>{item.itemType}</p>
                                            </div>
                                        </div>
                                        <button
                                            onClick={() => setExpandedItem(null)}
                                            className={styles.closeDetailsBtn}
                                            title="Close"
                                        >
                                            <Icons.ChevronUp />
                                        </button>
                                    </div>

                                    <p className={styles.detailsDescription}>{item.details.description}</p>

                                    <div className={styles.detailsGrid}>
                                        {item.details.location && (
                                            <div className={styles.detailItem}>
                                                <div className={styles.detailIcon}><Icons.MapPin /></div>
                                                <div>
                                                    <p className={styles.detailLabel}>Location</p>
                                                    <p className={styles.detailValue}>{item.details.location}</p>
                                                </div>
                                            </div>
                                        )}

                                        {item.details.price && (
                                            <div className={styles.detailItem}>
                                                <div className={styles.detailIcon}><Icons.Euro /></div>
                                                <div>
                                                    <p className={styles.detailLabel}>Price</p>
                                                    <p className={styles.detailValue}>{item.details.price}</p>
                                                </div>
                                            </div>
                                        )}

                                        {item.details.openingHours && (
                                            <div className={styles.detailItem}>
                                                <div className={styles.detailIcon}><Icons.Clock /></div>
                                                <div>
                                                    <p className={styles.detailLabel}>Hours</p>
                                                    <p className={styles.detailValue}>{item.details.openingHours}</p>
                                                </div>
                                            </div>
                                        )}

                                        {(item.details.checkInTime || item.details.checkOutTime) && (
                                            <div className={styles.detailItem}>
                                                <div className={styles.detailIcon}><Icons.Clock /></div>
                                                <div>
                                                    <p className={styles.detailLabel}>Check-in / Out</p>
                                                    <p className={styles.detailValue}>
                                                        {item.details.checkInTime && `In: ${item.details.checkInTime}`}
                                                        {item.details.checkInTime && item.details.checkOutTime && ' / '}
                                                        {item.details.checkOutTime && `Out: ${item.details.checkOutTime}`}
                                                    </p>
                                                </div>
                                            </div>
                                        )}
                                    </div>

                                    {item.details.amenities && (
                                        <div className={`${styles.infoBox} ${styles.amenitiesBox}`}>
                                            <p className={styles.infoBoxTitle}>Amenities</p>
                                            <p className={styles.infoBoxText}>{item.details.amenities}</p>
                                        </div>
                                    )}

                                    {item.details.additionalInfo && (
                                        <div className={styles.infoBox} style={{ backgroundColor: '#fffbeb', border: '1px solid #fef3c7' }}>
                                            <p className={styles.infoBoxTitle}>Additional Info</p>
                                            <p className={styles.infoBoxText}>{item.details.additionalInfo}</p>
                                        </div>
                                    )}

                                    {item.details.url && (
                                        <a
                                            href={item.details.url}
                                            target="_blank"
                                            rel="noopener noreferrer"
                                            className={styles.visitLink}
                                        >
                                            Visit Website
                                            <Icons.ExternalLink />
                                        </a>
                                    )}
                                </div>
                            )
                        ))}
                    </div>
                </div>
            ))}
        </div>
    );
}